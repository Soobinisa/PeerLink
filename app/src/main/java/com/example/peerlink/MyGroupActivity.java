package com.example.peerlink;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyGroupActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerMyGroups;
    private EditText etSearchGroups;
    private TextView tvEmptyGroups;
    private TextView tvMyGroupsSubtitle;
    private Button btnJoined, btnCreated, btnBackMyGroups;

    private MyGroupsAdapter adapter;
    private List<StudyGroup> currentGroups = new ArrayList<>();

    private boolean showingJoined = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_group);

        databaseHelper = new DatabaseHelper(this);

        btnBackMyGroups = findViewById(R.id.btnBackMyGroups);
        tvMyGroupsSubtitle = findViewById(R.id.tvMyGroupsSubtitle);
        recyclerMyGroups = findViewById(R.id.recyclerMyGroups);
        etSearchGroups = findViewById(R.id.etSearchGroups);
        tvEmptyGroups = findViewById(R.id.tvEmptyGroups);
        btnJoined = findViewById(R.id.btnJoined);
        btnCreated = findViewById(R.id.btnCreated);

        btnBackMyGroups.setOnClickListener(v -> finish());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            tvMyGroupsSubtitle.setText("Groups for " + user.getEmail());
        }

        recyclerMyGroups.setLayoutManager(new LinearLayoutManager(this));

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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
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
        int purple = Color.rgb(112, 78, 190);
        if (showingJoined) {
            btnJoined.setBackgroundTintList(ColorStateList.valueOf(purple));
            btnJoined.setTextColor(Color.WHITE);
            btnCreated.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            btnCreated.setTextColor(purple);
        } else {
            btnCreated.setBackgroundTintList(ColorStateList.valueOf(purple));
            btnCreated.setTextColor(Color.WHITE);
            btnJoined.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            btnJoined.setTextColor(purple);
        }
    }

    private void loadGroups() {
        currentGroups = showingJoined
                ? databaseHelper.getJoinedGroups()
                : databaseHelper.getCreatedGroups();

        if (currentGroups == null) {
            currentGroups = new ArrayList<>();
        }

        filterGroups(etSearchGroups.getText().toString());
    }

    private void filterGroups(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<StudyGroup> filtered = new ArrayList<>();

        for (StudyGroup group : currentGroups) {
            String title = group.getTitle() != null ? group.getTitle().toLowerCase(Locale.ROOT) : "";
            String category = group.getCategory() != null ? group.getCategory().toLowerCase(Locale.ROOT) : "";
            if (query.isEmpty() || title.contains(query) || category.contains(query)) {
                filtered.add(group);
            }
        }

        adapter = new MyGroupsAdapter(
                filtered,
                showingJoined,
                (group, action) -> {
                    if ("leave".equals(action)) {
                        boolean success = databaseHelper.leaveGroup(group.getId());
                        if (success) {
                            Toast.makeText(this, "You left the group.", Toast.LENGTH_SHORT).show();
                            loadGroups();
                        }
                    } else if ("edit".equals(action)) {
                        showEditGroupDialog(group);
                    } else if ("delete".equals(action)) {
                        new AlertDialog.Builder(this)
                                .setTitle("Delete Group")
                                .setMessage("Delete \"" + group.getTitle() + "\"? This cannot be undone.")
                                .setPositiveButton("Delete", (dialog, which) -> {
                                    if (group.getId() <= 0) {
                                        Toast.makeText(this, "Invalid group ID.", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    boolean deleted = databaseHelper.deleteGroup(group.getId());
                                    if (deleted) {
                                        Toast.makeText(this, "Group deleted.", Toast.LENGTH_SHORT).show();
                                        loadGroups();
                                    } else {
                                        Toast.makeText(this, "Could not delete group.", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }
        );

        recyclerMyGroups.setAdapter(adapter);

        if (filtered.isEmpty()) {
            tvEmptyGroups.setVisibility(View.VISIBLE);
            recyclerMyGroups.setVisibility(View.GONE);
            if (query.isEmpty()) {
                tvEmptyGroups.setText(showingJoined
                        ? "You haven't joined any groups yet."
                        : "You haven't created any groups yet.");
            } else {
                tvEmptyGroups.setText("No matching groups found.");
            }
        } else {
            tvEmptyGroups.setVisibility(View.GONE);
            recyclerMyGroups.setVisibility(View.VISIBLE);
        }
    }

    private void showEditGroupDialog(StudyGroup group) {
        if (group.getId() <= 0) {
            Toast.makeText(this, "Invalid group ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Title");
        etTitle.setText(group.getTitle());
        container.addView(etTitle);

        EditText etCategory = new EditText(this);
        etCategory.setHint("Category");
        etCategory.setText(group.getCategory());
        container.addView(etCategory);

        EditText etDescription = new EditText(this);
        etDescription.setHint("Description");
        container.addView(etDescription);

        EditText etMaxMembers = new EditText(this);
        etMaxMembers.setHint("Max members (e.g. 5)");
        etMaxMembers.setInputType(InputType.TYPE_CLASS_NUMBER);
        container.addView(etMaxMembers);

        EditText etSchedule = new EditText(this);
        etSchedule.setHint("Schedule");
        etSchedule.setText(group.getSchedule());
        container.addView(etSchedule);

        new AlertDialog.Builder(this)
                .setTitle("Edit Group")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = etTitle.getText().toString().trim();
                    String newCategory = etCategory.getText().toString().trim();
                    String newDesc = etDescription.getText().toString().trim();
                    String newSchedule = etSchedule.getText().toString().trim();
                    String maxStr = etMaxMembers.getText().toString().trim();

                    if (newTitle.isEmpty() || newCategory.isEmpty()) {
                        Toast.makeText(this, "Title and category are required.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int maxMembers = 5;
                    if (!maxStr.isEmpty()) {
                        try {
                            maxMembers = Integer.parseInt(maxStr);
                        } catch (NumberFormatException ignored) {
                        }
                    }

                    boolean updated = databaseHelper.updateGroup(
                            group.getId(),
                            newTitle,
                            newCategory,
                            newDesc,
                            maxMembers,
                            newSchedule
                    );

                    if (updated) {
                        Toast.makeText(this, "Group updated.", Toast.LENGTH_SHORT).show();
                        loadGroups();
                    } else {
                        Toast.makeText(this, "Could not update group.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && recyclerMyGroups != null) {
            loadGroups();
        }
    }
}