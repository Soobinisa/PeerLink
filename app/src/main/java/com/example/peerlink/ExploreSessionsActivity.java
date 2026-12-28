package com.example.peerlink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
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
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.LatLng;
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

    private LatLng userPoint = new LatLng(3.0695, 101.5015);
    private LatLng selectedPoint = new LatLng(3.0718, 101.5037);
    private String selectedLocationName = "Library Level 2";
    private int selectedPeerCount = 4;
    private boolean joined = false;

    private TextView tvSessionLocation;
    private TextView tvSessionTitle;
    private TextView tvSessionMeta;
    private MaterialButton btnJoinSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_sessions);

        client = LocationServices.getFusedLocationProviderClient(this);

        tvSessionLocation = findViewById(R.id.tvSessionLocation);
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
            if (mMap != null) mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(selectedPoint, 17f));
        });

        btnDirections.setOnClickListener(v -> {
            Uri uri = Uri.parse("google.navigation:q=" + selectedPoint.latitude + "," + selectedPoint.longitude);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setPackage("com.google.android.apps.maps");
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("geo:" + selectedPoint.latitude + "," + selectedPoint.longitude)));
            }
        });

        btnJoinSession.setOnClickListener(v -> {
            joined = !joined;
            int displayPeers = joined ? selectedPeerCount + 1 : selectedPeerCount;
            btnJoinSession.setText(joined ? "Joined" : "Join Session");
            tvSessionMeta.setText("356 m   •   " + displayPeers + " Peers");
            Toast.makeText(
                    this,
                    joined ? "Joined " + selectedLocationName : "Left " + selectedLocationName,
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

        LatLng peer1 = new LatLng(3.0732, 101.5018);
        LatLng peer2 = new LatLng(3.0706, 101.5054);

        Marker mLibrary = mMap.addMarker(new MarkerOptions()
                .position(selectedPoint)
                .title("Library Level 2"));
        if (mLibrary != null) mLibrary.setTag(new String[]{"Library Level 2", "ICT602 · Quiz 2 Prep", "4"});

        Marker mPeer1 = mMap.addMarker(new MarkerOptions()
                .position(peer1)
                .title("Faculty of Computing"));
        if (mPeer1 != null) mPeer1.setTag(new String[]{"Faculty of Computing", "ICT550 · Data Lab", "3"});

        Marker mPeer2 = mMap.addMarker(new MarkerOptions()
                .position(peer2)
                .title("Student Centre"));
        if (mPeer2 != null) mPeer2.setTag(new String[]{"Student Centre", "CSC574 · Group Review", "5"});

        drawDashedRoute(userPoint, selectedPoint);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(selectedPoint, 16.5f));

        mMap.setOnMarkerClickListener(marker -> {
            Object tag = marker.getTag();
            if (tag instanceof String[]) {
                String[] info = (String[]) tag;
                selectedPoint = marker.getPosition();
                selectedLocationName = info[0];
                selectedPeerCount = Integer.parseInt(info[2]);
                joined = false;

                tvSessionLocation.setText(info[0]);
                tvSessionTitle.setText(info[1]);
                tvSessionMeta.setText("356 m   •   " + info[2] + " Peers");
                btnJoinSession.setText("Join Session");

                drawDashedRoute(userPoint, selectedPoint);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(selectedPoint, 17f));
            }
            return true;
        });

        checkLocationPermission();
    }

    private void drawDashedRoute(LatLng start, LatLng end) {
        if (routeLine != null) routeLine.remove();
        List<PatternItem> pattern = Arrays.asList(new Dash(24f), new Gap(16f));
        routeLine = mMap.addPolyline(new PolylineOptions()
                .add(start, end)
                .color(Color.parseColor("#5B2EFF"))
                .width(8f)
               );
    }

    private void searchLocation(String query) {
        if (query.isEmpty() || mMap == null) return;
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> results = geocoder.getFromLocationName(query, 1);
            if (results != null && !results.isEmpty()) {
                Address address = results.get(0);
                LatLng target = new LatLng(address.getLatitude(), address.getLongitude());
                selectedPoint = target;
                selectedLocationName = query;
                tvSessionLocation.setText(query);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 16.5f));
                drawDashedRoute(userPoint, target);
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
                userPoint = new LatLng(location.getLatitude(), location.getLongitude());
                drawDashedRoute(userPoint, selectedPoint);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && mMap != null) {
            checkLocationPermission();
        }
    }
}