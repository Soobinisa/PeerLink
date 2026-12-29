package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GroupDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_details);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvMembers = findViewById(R.id.tvDetailMembers);
        TextView tvSchedule = findViewById(R.id.tvDetailSchedule);

        Button btnJoin = findViewById(R.id.btnJoinDetail);
        Button btnBack = findViewById(R.id.btnBackDetail);

        int groupId = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String category = getIntent().getStringExtra("category");
        String members = getIntent().getStringExtra("members");
        String schedule = getIntent().getStringExtra("schedule");

        String safeTitle = title != null ? title : "Study Group";
        String safeCategory = category != null ? category : "";
        String safeMembers = members != null ? members : "";
        String safeSchedule = schedule != null ? schedule : "";

        tvTitle.setText(safeTitle);
        tvCategory.setText(safeCategory);
        tvMembers.setText(safeMembers);
        tvSchedule.setText(safeSchedule);

        btnBack.setOnClickListener(v -> finish());

        btnJoin.setOnClickListener(v -> {
            Toast.makeText(this, "Joined group!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(GroupDetailsActivity.this, GroupWorkspaceActivity.class);
            intent.putExtra(GroupWorkspaceActivity.EXTRA_GROUP_ID, groupId);
            intent.putExtra(GroupWorkspaceActivity.EXTRA_GROUP_TITLE, safeTitle);
            intent.putExtra(GroupWorkspaceActivity.EXTRA_GROUP_CATEGORY, safeCategory);
            intent.putExtra(GroupWorkspaceActivity.EXTRA_GROUP_SCHEDULE, safeSchedule);
            startActivity(intent);
            finish();
        });
    }
}