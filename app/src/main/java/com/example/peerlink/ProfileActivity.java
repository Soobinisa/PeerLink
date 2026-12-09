
package com.example.peerlink;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etCourse, etSemester, etBio, etInterests;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferences = getSharedPreferences("PeerLinkProfile",
                MODE_PRIVATE);

        etName = findViewById(R.id.etProfileName);
        etCourse = findViewById(R.id.etProfileCourse);
        etSemester = findViewById(R.id.etProfileSemester);
        etBio = findViewById(R.id.etProfileBio);
        etInterests = findViewById(R.id.etProfileInterests);

        Button btnSave = findViewById(R.id.btnSaveProfile);
        Button btnBack = findViewById(R.id.btnBackProfile);

        loadProfile();

        btnSave.setOnClickListener(v -> saveProfile());

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadProfile() {
        etName.setText(preferences.getString("name", ""));
        etCourse.setText(preferences.getString("course", ""));
        etSemester.setText(preferences.getString("semester", ""));
        etBio.setText(preferences.getString("bio", ""));
        etInterests.setText(preferences.getString("interests", ""));
    }

    private void saveProfile() {

        String name = etName.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        String interests = etInterests.getText().toString().trim();

        if (name.isEmpty() || course.isEmpty() ||
                semester.isEmpty()) {
            Toast.makeText(this,
                    "Please fill in your name, course and semester.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        preferences.edit()
                .putString("name", name)
                .putString("course", course)
                .putString("semester", semester)
                .putString("bio", bio)
                .putString("interests", interests)
                .apply();

        Toast.makeText(this,
                "Profile saved successfully!",
                Toast.LENGTH_SHORT).show();
    }
}
