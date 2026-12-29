package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class GroupWorkspaceActivity extends AppCompatActivity {

    public static final String EXTRA_GROUP_ID = "extra_group_id";
    public static final String EXTRA_GROUP_TITLE = "extra_group_title";
    public static final String EXTRA_GROUP_CATEGORY = "extra_group_category";
    public static final String EXTRA_GROUP_SCHEDULE = "extra_group_schedule";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_workspace);

        int groupId = getIntent().getIntExtra(EXTRA_GROUP_ID, -1);
        String title = getIntent().getStringExtra(EXTRA_GROUP_TITLE);
        String category = getIntent().getStringExtra(EXTRA_GROUP_CATEGORY);
        String schedule = getIntent().getStringExtra(EXTRA_GROUP_SCHEDULE);

        TextView tvTitle = findViewById(R.id.tvWorkspaceTitle);
        TextView tvMeta = findViewById(R.id.tvWorkspaceMeta);
        TextView tvStatus = findViewById(R.id.tvWorkspaceStatus);

        tvTitle.setText(title != null && !title.isEmpty() ? title : "Group Workspace");

        String meta = (category != null && !category.isEmpty() ? category : "Study Group")
                + (schedule != null && !schedule.isEmpty() ? " · " + schedule : "");
        tvMeta.setText(meta);

        MaterialButton btnBack = findViewById(R.id.btnBackWorkspace);
        MaterialButton btnAttendance = findViewById(R.id.btnAttendance);
        MaterialButton btnShareNotes = findViewById(R.id.btnShareNotes);
        MaterialButton btnMaterials = findViewById(R.id.btnMaterials);

        btnBack.setOnClickListener(v -> finish());

        btnAttendance.setOnClickListener(v -> {
            tvStatus.setText("Attendance marked for group #" + groupId + ".");
            Toast.makeText(this, "Attendance module (next step)", Toast.LENGTH_SHORT).show();
        });

        btnShareNotes.setOnClickListener(v -> {
            tvStatus.setText("Opening Share Notes for " + tvTitle.getText() + ".");
            Toast.makeText(this, "Share Notes module (next step)", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(GroupWorkspaceActivity.this, ShareNotesActivity.class);
            intent.putExtra(EXTRA_GROUP_ID, groupId);
            intent.putExtra(EXTRA_GROUP_TITLE, tvTitle.getText().toString());
            startActivity(intent);
        });

        btnMaterials.setOnClickListener(v -> {
            tvStatus.setText("Opening Materials for " + tvTitle.getText() + ".");
            Toast.makeText(this, "Materials module (next step)", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(GroupWorkspaceActivity.this, MaterialsActivity.class);
            intent.putExtra(EXTRA_GROUP_ID, groupId);
            intent.putExtra(EXTRA_GROUP_TITLE, tvTitle.getText().toString());
            startActivity(intent);
        });
    }
}