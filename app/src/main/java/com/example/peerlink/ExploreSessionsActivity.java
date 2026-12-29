package com.example.peerlink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PatternItem;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ExploreSessionsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 44;

    private GoogleMap mMap;
    private FusedLocationProviderClient client;
    private Polyline routeLine;
    private Marker currentLocationMarker;
    private Marker destinationMarker;

    private LatLng userPoint = null;
    private String currentAreaName = "Waiting for GPS...";

    private LatLng selectedPoint = null;
    private String selectedLocationName = "";
    private boolean destinationConfirmed = false;

    private TextView tvSessionLocation;
    private TextView tvSessionType;
    private TextView tvSessionTitle;
    private TextView tvSessionMeta;
    private MaterialButton btnJoinSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_sessions);

        client = LocationServices.getFusedLocationProviderClient(this);

        tvSessionLocation = findViewById(R.id.tvSessionLocation);
        tvSessionType = findViewById(R.id.tvSessionType);
        tvSessionTitle = findViewById(R.id.tvSessionTitle);
        tvSessionMeta = findViewById(R.id.tvSessionMeta);
        btnJoinSession = findViewById(R.id.btnJoinSession);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (isTaskRoot()) {
                startActivity(new Intent(this, HomeActivity.class));
            }
            finish();
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupControls();
    }

    private void setupControls() {
        MaterialButton btnZoomIn = findViewById(R.id.btnZoomIn);
        MaterialButton btnZoomOut = findViewById(R.id.btnZoomOut);
        MaterialButton btnRecenter = findViewById(R.id.btnRecenter);
        MaterialButton btnDirections = findViewById(R.id.btnDirections);
        EditText etSearchLocation = findViewById(R.id.etSearchLocation);

        btnZoomIn.setOnClickListener(v -> {
            if (mMap != null) mMap.animateCamera(CameraUpdateFactory.zoomIn());
        });

        btnZoomOut.setOnClickListener(v -> {
            if (mMap != null) mMap.animateCamera(CameraUpdateFactory.zoomOut());
        });

        btnRecenter.setOnClickListener(v -> {
            if (mMap == null) return;
            if (userPoint != null && selectedPoint != null) {
                focusRouteBounds();
            } else if (selectedPoint != null) {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(selectedPoint, 17f));
            } else if (userPoint != null) {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userPoint, 16.5f));
            } else {
                checkLocationPermission();
            }
        });

        btnDirections.setOnClickListener(v -> {
            if (selectedPoint == null) {
                Toast.makeText(this, "Please choose a destination first.", Toast.LENGTH_SHORT).show();
                return;
            }
            String originParam = userPoint != null
                    ? "&origin=" + userPoint.latitude + "," + userPoint.longitude
                    : "";
            Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1"
                    + originParam
                    + "&destination=" + selectedPoint.latitude + "," + selectedPoint.longitude
                    + "&travelmode=driving");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });

        btnJoinSession.setOnClickListener(v -> {
            if (selectedPoint == null) {
                Toast.makeText(this, "Search or long-press the map to choose a location.", Toast.LENGTH_SHORT).show();
                return;
            }
            destinationConfirmed = !destinationConfirmed;
            btnJoinSession.setText(destinationConfirmed ? "Destination Set" : "Set Destination");
            updateRouteAndMeta();
            Toast.makeText(
                    this,
                    destinationConfirmed
                            ? "Destination locked from " + currentAreaName + " to " + selectedLocationName
                            : "Destination lock cleared",
                    Toast.LENGTH_SHORT
            ).show();
        });

        etSearchLocation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchLocation(etSearchLocation.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(false);
        mMap.getUiSettings().setCompassEnabled(true);

        // Long-press the map to set a destination
        mMap.setOnMapLongClickListener(latLng -> {
            String label = resolveAddressLabel(latLng);
            setDestination(latLng, label, "Custom Pin", true);
        });

        checkLocationPermission();
    }

    private void updateCurrentLocationMarker(LatLng point) {
        userPoint = point;
        currentAreaName = resolveAreaLabel(point);

        if (mMap == null) return;
        if (currentLocationMarker != null) {
            currentLocationMarker.remove();
        }
        currentLocationMarker = mMap.addMarker(new MarkerOptions()
                .position(point)
                .title("Your Location: " + currentAreaName)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        tvSessionTitle.setText("From: " + currentAreaName);
    }

    private void setDestination(LatLng target, String name, String typeLabel, boolean animateCamera) {
        selectedPoint = target;
        selectedLocationName = name;
        destinationConfirmed = false;

        if (destinationMarker != null) {
            destinationMarker.remove();
            destinationMarker = null;
        }
        if (mMap != null) {
            destinationMarker = mMap.addMarker(new MarkerOptions()
                    .position(target)
                    .title("Destination: " + name)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)));
            if (destinationMarker != null) {
                destinationMarker.showInfoWindow();
            }
        }

        tvSessionLocation.setText(name);
        tvSessionType.setText(typeLabel);
        tvSessionTitle.setText("From: " + currentAreaName);
        btnJoinSession.setText("Set Destination");

        updateRouteAndMeta();

        if (animateCamera && mMap != null) {
            if (userPoint != null) {
                focusRouteBounds();
            } else {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 16.5f));
            }
        }
    }

    private void updateRouteAndMeta() {
        tvSessionTitle.setText("From: " + currentAreaName);

        if (selectedPoint == null) {
            tvSessionMeta.setText("Current area: " + currentAreaName);
            return;
        }

        if (userPoint == null) {
            tvSessionMeta.setText("Waiting for your GPS location...");
            return;
        }

        drawDashedRoute(userPoint, selectedPoint);

        float[] results = new float[1];
        Location.distanceBetween(
                userPoint.latitude, userPoint.longitude,
                selectedPoint.latitude, selectedPoint.longitude,
                results
        );
        float meters = results[0];
        String distanceText = meters >= 1000f
                ? String.format(Locale.getDefault(), "%.2f km", meters / 1000f)
                : Math.round(meters) + " m";

        String statusText = destinationConfirmed ? "Ready to navigate" : "Route active";
        tvSessionMeta.setText(distanceText + "  •  To: " + selectedLocationName + " (" + statusText + ")");
    }

    private void focusRouteBounds() {
        if (mMap == null || userPoint == null || selectedPoint == null) return;
        LatLngBounds bounds = new LatLngBounds.Builder()
                .include(userPoint)
                .include(selectedPoint)
                .build();
        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 140));
    }

    private String resolveAreaLabel(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addr = addresses.get(0);
                if (addr.getSubLocality() != null && addr.getLocality() != null) {
                    return addr.getSubLocality() + ", " + addr.getLocality();
                }
                if (addr.getLocality() != null) {
                    return addr.getLocality();
                }
                if (addr.getSubAdminArea() != null) {
                    return addr.getSubAdminArea();
                }
            }
        } catch (IOException ignored) {
        }
        return String.format(Locale.getDefault(), "%.4f, %.4f", latLng.latitude, latLng.longitude);
    }

    private String resolveAddressLabel(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addr = addresses.get(0);
                if (addr.getThoroughfare() != null) return addr.getThoroughfare();
                if (addr.getFeatureName() != null) return addr.getFeatureName();
                if (addr.getLocality() != null) return addr.getLocality();
            }
        } catch (IOException ignored) {
        }
        return String.format(Locale.getDefault(), "%.4f, %.4f", latLng.latitude, latLng.longitude);
    }

    private void drawDashedRoute(LatLng start, LatLng end) {
        if (mMap == null) return;
        if (routeLine != null) routeLine.remove();
        List<PatternItem> pattern = Arrays.asList(new Dash(24f), new Gap(16f));
        routeLine = mMap.addPolyline(new PolylineOptions()
                .add(start, end)
                .color(Color.parseColor("#5B2EFF"))
                .width(8f)
                .pattern(pattern));
    }

    private void searchLocation(String query) {
        if (query.isEmpty() || mMap == null) return;
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> results = geocoder.getFromLocationName(query, 1);
            if (results != null && !results.isEmpty()) {
                Address address = results.get(0);
                LatLng target = new LatLng(address.getLatitude(), address.getLongitude());
                String label = address.getFeatureName() != null ? address.getFeatureName() : query;
                setDestination(target, label, "Search", true);
            } else {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Search unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
            return;
        }
        mMap.setMyLocationEnabled(true);
        client.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng now = new LatLng(location.getLatitude(), location.getLongitude());
                updateCurrentLocationMarker(now);

                if (selectedPoint == null) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(now, 16.5f));
                    tvSessionMeta.setText("Current area: " + currentAreaName);
                } else {
                    updateRouteAndMeta();
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && mMap != null) {
            checkLocationPermission();
        }
    }
}