package com.example.peerlink;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewRecents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Sample data matching your UI design
        List<StudyGroup> groupList = new ArrayList<>();
        groupList.add(new StudyGroup("CS101 Study Group", "Computer Sciences", "8/10 members", "Tue, 2:00 PM"));
        groupList.add(new StudyGroup("ICT603 Study Group", "Computer Sciences", "8/10 members", "Wed, 2:00 PM"));

        StudyGroupAdapter adapter = new StudyGroupAdapter(groupList);
        recyclerView.setAdapter(adapter);
    }
}