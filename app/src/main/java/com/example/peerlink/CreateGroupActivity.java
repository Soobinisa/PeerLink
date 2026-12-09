
package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateGroupActivity extends AppCompatActivity {

    EditText etGroupName, etGroupDescription;
    EditText etMaxMembers, etStudySchedule;
    Spinner spGroupCategory;
    Button btnSubmitGroup;
    TextView btnBackCreate;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        databaseHelper = new DatabaseHelper(this);

        etGroupName = findViewById(R.id.etGroupName);
        etGroupDescription = findViewById(R.id.etGroupDescription);
        etMaxMembers = findViewById(R.id.etMaxMembers);
        etStudySchedule = findViewById(R.id.etStudySchedule);
        spGroupCategory = findViewById(R.id.spGroupCategory);
        btnSubmitGroup = findViewById(R.id.btnSubmitGroup);
        btnBackCreate = findViewById(R.id.btnBackCreate);

        String[] categories = {
                "Select a Subject",
                "Programming",
                "Database",
                "Mathematics",
                "Web Development",
                "Networking",
                "Software Engineering",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spGroupCategory.setAdapter(adapter);

        btnBackCreate.setOnClickListener(v -> finish());

        btnSubmitGroup.setOnClickListener(v -> createGroup());
    }

    private void createGroup() {

        String name = etGroupName.getText().toString().trim();
        String description = etGroupDescription.getText().toString().trim();
        String membersText = etMaxMembers.getText().toString().trim();
        String schedule = etStudySchedule.getText().toString().trim();
        String category = spGroupCategory.getSelectedItem().toString();

        if (name.isEmpty()) {
            etGroupName.setError("Please enter a group name");
            etGroupName.requestFocus();
            return;
        }

        if (category.equals("Select a Subject")) {
            Toast.makeText(this, "Please select a subject",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            etGroupDescription.setError("Please enter a description");
            etGroupDescription.requestFocus();
            return;
        }

        if (membersText.isEmpty()) {
            etMaxMembers.setError("Please enter maximum members");
            etMaxMembers.requestFocus();
            return;
        }

        int maxMembers;

        try {
            maxMembers = Integer.parseInt(membersText);
        } catch (NumberFormatException e) {
            etMaxMembers.setError("Please enter a valid number");
            return;
        }

        if (maxMembers < 2 || maxMembers > 100) {
            etMaxMembers.setError("Enter a number between 2 and 100");
            etMaxMembers.requestFocus();
            return;
        }

        if (schedule.isEmpty()) {
            etStudySchedule.setError("Please enter a study schedule");
            etStudySchedule.requestFocus();
            return;
        }

        boolean inserted = databaseHelper.insertGroup(
                name, category, description, maxMembers, schedule
        );

        if (inserted) {
            Toast.makeText(this, "Study group created successfully!",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    CreateGroupActivity.this, MainActivity.class
            );

            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Failed to create group. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
