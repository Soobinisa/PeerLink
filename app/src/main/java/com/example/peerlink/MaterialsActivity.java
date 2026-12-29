package com.example.peerlink;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MaterialsActivity extends AppCompatActivity {

    private int groupId;
    private String groupTitle;
    private RecyclerView rvMaterials;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_materials);

        groupId = getIntent().getIntExtra(GroupWorkspaceActivity.EXTRA_GROUP_ID, -1);
        groupTitle = getIntent().getStringExtra(GroupWorkspaceActivity.EXTRA_GROUP_TITLE);

        TextView tvGroup = findViewById(R.id.tvMaterialsGroup);
        tvGroup.setText(groupTitle != null && !groupTitle.isEmpty() ? groupTitle : "Study Group");

        MaterialButton btnBack = findViewById(R.id.btnBackMaterials);
        btnBack.setOnClickListener(v -> finish());

        tvEmpty = findViewById(R.id.tvEmptyMaterials);
        rvMaterials = findViewById(R.id.rvMaterials);
        rvMaterials.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMaterials();
    }

    private void loadMaterials() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<GroupMaterial> materials = dbHelper.getMaterialsForGroup(groupId);
        if (materials.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvMaterials.setAdapter(null);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvMaterials.setAdapter(new MaterialsAdapter(materials));
        }
    }
}