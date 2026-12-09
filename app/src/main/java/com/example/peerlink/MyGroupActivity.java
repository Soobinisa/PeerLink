
package com.example.peerlink;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyGroupActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerMyGroups;
    private EditText etSearchGroups;
    private TextView tvEmptyGroups;
    private Button btnJoined, btnCreated;

    private MyGroupsAdapter adapter;
    private List<StudyGroup> currentGroups = new ArrayList<>();

    private boolean showingJoined = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_group);

        databaseHelper = new DatabaseHelper(this);

        recyclerMyGroups = findViewById(R.id.recyclerMyGroups);
        etSearchGroups = findViewById(R.id.etSearchGroups);
        tvEmptyGroups = findViewById(R.id.tvEmptyGroups);
        btnJoined = findViewById(R.id.btnJoined);
        btnCreated = findViewById(R.id.btnCreated);

        recyclerMyGroups.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnJoined.setOnClickListener(v -> {
            showingJoined = true;
            updateTabs();
            loadGroups();
        });

        btnCreated.setOnClickListener(v -> {
            showingJoined = false;
            updateTabs();
            loadGroups();
        });

        etSearchGroups.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                filterGroups(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateTabs();
        loadGroups();
    }

    private void updateTabs() {
        if (showingJoined) {
            btnJoined.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.rgb(112, 78, 190)
                    )
            );
            btnJoined.setTextColor(android.graphics.Color.WHITE);

            btnCreated.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.WHITE
                    )
            );
            btnCreated.setTextColor(
                    android.graphics.Color.rgb(112, 78, 190)
            );
        } else {
            btnCreated.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.rgb(112, 78, 190)
                    )
            );
            btnCreated.setTextColor(android.graphics.Color.WHITE);

            btnJoined.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.WHITE
                    )
            );
            btnJoined.setTextColor(
                    android.graphics.Color.rgb(112, 78, 190)
            );
        }
    }

    private void loadGroups() {
        if (showingJoined) {
            currentGroups = databaseHelper.getJoinedGroups();
        } else {
            currentGroups = databaseHelper.getCreatedGroups();
        }

        filterGroups(etSearchGroups.getText().toString());
    }

    private void filterGroups(String keyword) {
        List<StudyGroup> filtered = new ArrayList<>();

        for (StudyGroup group : currentGroups) {
            if (group.getTitle().toLowerCase().contains(
                    keyword.toLowerCase()
            ) || group.getCategory().toLowerCase().contains(
                    keyword.toLowerCase()
            )) {
                filtered.add(group);
            }
        }

        adapter = new MyGroupsAdapter(
                filtered,
                showingJoined,
                (group, action) -> {
                    if (action.equals("leave")) {
                        boolean success =
                                databaseHelper.leaveGroup(group.getId());

                        if (success) {
                            Toast.makeText(this,
                                    "You left the group.",
                                    Toast.LENGTH_SHORT).show();
                            loadGroups();
                        }
                    }
                }
        );

        recyclerMyGroups.setAdapter(adapter);

        if (filtered.isEmpty()) {
            tvEmptyGroups.setVisibility(TextView.VISIBLE);
            recyclerMyGroups.setVisibility(RecyclerView.GONE);

            if (keyword.isEmpty()) {
                tvEmptyGroups.setText(showingJoined
                        ? "You haven't joined any groups yet."
                        : "You haven't created any groups yet.");
            } else {
                tvEmptyGroups.setText("No matching groups found.");
            }
        } else {
            tvEmptyGroups.setVisibility(TextView.GONE);
            recyclerMyGroups.setVisibility(RecyclerView.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && recyclerMyGroups != null) {
            loadGroups();
        }
    }
}
