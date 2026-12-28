package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewRecents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        databaseHelper = new DatabaseHelper(this);

        List<StudyGroup> groupList = new ArrayList<>();

        MaterialButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (isTaskRoot()) {
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                }
                finish();
            });
        }

        // Existing sample groups
        groupList.add(new StudyGroup(
                "CS101 Study Group",
                "Computer Sciences",
                "8/10 members",
                "Tue, 2:00 PM"
        ));

        groupList.add(new StudyGroup(
                "ICT603 Study Group",
                "Computer Sciences",
                "8/10 members",
                "Wed, 2:00 PM"
        ));

        // Groups created by users
        groupList.addAll(databaseHelper.getAllGroups());

        StudyGroupAdapter adapter = new StudyGroupAdapter(groupList);
        recyclerView.setAdapter(adapter);
    }
}