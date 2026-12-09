
package com.example.peerlink;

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

        String title = getIntent().getStringExtra("title");
        String category = getIntent().getStringExtra("category");
        String members = getIntent().getStringExtra("members");
        String schedule = getIntent().getStringExtra("schedule");

        tvTitle.setText(title != null ? title : "Study Group");
        tvCategory.setText(category != null ? category : "");
        tvMembers.setText(members != null ? members : "");
        tvSchedule.setText(schedule != null ? schedule : "");

        btnBack.setOnClickListener(v -> finish());

        btnJoin.setOnClickListener(v ->
                Toast.makeText(this,
                        "Join request submitted!",
                        Toast.LENGTH_SHORT).show()
        );
    }
}
