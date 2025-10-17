package com.example.park_easy;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private MaterialToolbar notificationToolbar;
    private RecyclerView notificationsRecyclerView;
    private NotificationAdapter notificationAdapter;
    private List<Notification> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        notificationToolbar = findViewById(R.id.notification_toolbar);
        notificationsRecyclerView = findViewById(R.id.notifications_recycler_view);

        // Handle back navigation
        notificationToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Setup RecyclerView
        notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notificationList = generateDummyNotifications();
        notificationAdapter = new NotificationAdapter(notificationList);
        notificationsRecyclerView.setAdapter(notificationAdapter);
    }

    private List<Notification> generateDummyNotifications() {
        List<Notification> notifications = new ArrayList<>();
        notifications.add(new Notification("Payment Successful", "Your payment for parking slot A1 was successful.", "10:00 AM", R.drawable.ic_notification));
        notifications.add(new Notification("Booking Confirmed", "Your booking for slot B2 is confirmed.", "11:30 AM", R.drawable.ic_notification));
        notifications.add(new Notification("Parking Reminder", "Your parking session for slot C3 will expire in 15 minutes.", "1:45 PM", R.drawable.ic_notification));
        return notifications;
    }
}
