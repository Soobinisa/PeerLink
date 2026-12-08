package com.example.peerlink;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private final List<NotificationItem> unreadList = new ArrayList<>();
    private final List<NotificationItem> readList = new ArrayList<>();
    private NotificationAdapter unreadAdapter;
    private NotificationAdapter readAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        ImageView btnBack = findViewById(R.id.btnBackNotif);
        TextView tvReadAll = findViewById(R.id.tvReadAll);
        TextView tvClearAll = findViewById(R.id.tvClearAll);
        RecyclerView rvUnread = findViewById(R.id.rvUnreadNotifications);
        RecyclerView rvRead = findViewById(R.id.rvReadNotifications);

        rvUnread.setLayoutManager(new LinearLayoutManager(this));
        rvRead.setLayoutManager(new LinearLayoutManager(this));

        unreadList.add(new NotificationItem(
                "Your Request to join CS101 has been accepted!",
                "2 mins ago",
                android.R.drawable.ic_popup_reminder,
                false
        ));
        unreadList.add(new NotificationItem(
                "Math Study Buddies session is Tomorrow!",
                "An hour ago",
                android.R.drawable.ic_menu_agenda,
                false
        ));

        readList.add(new NotificationItem(
                "Biology session is Tomorrow !",
                "A week ago",
                android.R.drawable.ic_menu_my_calendar,
                true
        ));

        unreadAdapter = new NotificationAdapter(unreadList, (position, item) -> {
            if (position != RecyclerView.NO_POSITION) {
                unreadList.remove(position);
                unreadAdapter.notifyItemRemoved(position);
                item.setRead(true);
                readList.add(0, item);
                readAdapter.notifyItemInserted(0);
            }
        });

        readAdapter = new NotificationAdapter(readList, (position, item) -> {
            // Optional: handle read notification click
        });

        rvUnread.setAdapter(unreadAdapter);
        rvRead.setAdapter(readAdapter);

        btnBack.setOnClickListener(v -> finish());

        tvReadAll.setOnClickListener(v -> {
            if (!unreadList.isEmpty()) {
                for (NotificationItem item : unreadList) {
                    item.setRead(true);
                }
                readList.addAll(0, unreadList);
                unreadList.clear();
                unreadAdapter.notifyDataSetChanged();
                readAdapter.notifyDataSetChanged();
            }
        });

        tvClearAll.setOnClickListener(v -> {
            readList.clear();
            readAdapter.notifyDataSetChanged();
        });
    }
}