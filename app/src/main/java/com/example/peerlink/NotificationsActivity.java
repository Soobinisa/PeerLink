package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private final List<NotificationItem> unreadList = new ArrayList<>();
    private final List<NotificationItem> readList = new ArrayList<>();

    private NotificationAdapter unreadAdapter;
    private NotificationAdapter readAdapter;

    private TextView tvUnreadEmpty;
    private TextView tvReadEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        TextView tvReadAll = findViewById(R.id.tvReadAll);
        TextView tvClearAll = findViewById(R.id.tvClearAll);

        RecyclerView rvUnread = findViewById(R.id.rvUnreadNotifications);
        RecyclerView rvRead = findViewById(R.id.rvReadNotifications);

        tvUnreadEmpty = new TextView(this);
        tvReadEmpty = new TextView(this);

        rvUnread.setLayoutManager(new LinearLayoutManager(this));
        rvRead.setLayoutManager(new LinearLayoutManager(this));

        // Sample notifications
        unreadList.add(new NotificationItem(
                "Your request to join CS101 has been accepted!",
                "2 mins ago",
                android.R.drawable.ic_popup_reminder,
                false
        ));

        unreadList.add(new NotificationItem(
                "Math Study Buddies session is tomorrow!",
                "An hour ago",
                android.R.drawable.ic_menu_agenda,
                false
        ));

        unreadList.add(new NotificationItem(
                "You have a new study group invitation!",
                "3 hours ago",
                android.R.drawable.ic_dialog_email,
                false
        ));

        readList.add(new NotificationItem(
                "Biology session is tomorrow!",
                "A week ago",
                android.R.drawable.ic_menu_my_calendar,
                true
        ));

        unreadAdapter = new NotificationAdapter(unreadList,
                (position, item) -> {
                    if (position != RecyclerView.NO_POSITION) {
                        unreadList.remove(position);
                        unreadAdapter.notifyItemRemoved(position);

                        item.setRead(true);

                        readList.add(0, item);
                        readAdapter.notifyItemInserted(0);

                        updateEmptyMessages();
                    }
                });

        readAdapter = new NotificationAdapter(readList,
                (position, item) -> {
                    // Already read
                });

        rvUnread.setAdapter(unreadAdapter);
        rvRead.setAdapter(readAdapter);

        btnBack.setOnClickListener(v -> {
            if (isTaskRoot()) {
                Intent intent = new Intent(NotificationsActivity.this, HomeActivity.class);
                startActivity(intent);
            }
            finish();
        });

        tvReadAll.setOnClickListener(v -> {
            if (!unreadList.isEmpty()) {
                for (NotificationItem item : unreadList) {
                    item.setRead(true);
                }

                readList.addAll(0, unreadList);
                unreadList.clear();

                unreadAdapter.notifyDataSetChanged();
                readAdapter.notifyDataSetChanged();

                updateEmptyMessages();
            }
        });

        tvClearAll.setOnClickListener(v -> {
            readList.clear();
            readAdapter.notifyDataSetChanged();

            updateEmptyMessages();
        });

        updateEmptyMessages();
    }

    private void updateEmptyMessages() {
        if (unreadList.isEmpty()) {
            tvUnreadEmpty.setText("You're all caught up! 🎉");
        }

        if (readList.isEmpty()) {
            tvReadEmpty.setText("No earlier notifications.");
        }
    }
}