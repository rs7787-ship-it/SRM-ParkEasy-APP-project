package com.example.park_easy;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";

    private ParkingSlotAdapter parkingSlotAdapter;
    private MapBlockAdapter mapBlockAdapter;
    private List<ParkingSlot> allParkingSlots = new ArrayList<>();

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private TextView currentBookingTitle;
    private View currentBookingItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        // Specify the database URL
        mDatabase = FirebaseDatabase.getInstance("https://park-easy-1a682-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        // Check if user is logged in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // Not logged in, redirect to SignInActivity
            startActivity(new Intent(this, SignInActivity.class));
            finish();
            return;
        }

        // Initialize views
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        TextView welcomeTitle = findViewById(R.id.welcome_title);
        currentBookingTitle = findViewById(R.id.current_booking_title);
        currentBookingItem = findViewById(R.id.current_booking_item);
        CardView profileCard = findViewById(R.id.profile_card);
        CardView notificationsCard = findViewById(R.id.notifications_card);
        CardView extendBookingCard = findViewById(R.id.extend_booking_card);
        RecyclerView parkingSlotsRecyclerView = findViewById(R.id.parking_slots_recycler_view);
        RecyclerView mapViewRecyclerView = findViewById(R.id.map_view_recycler_view);

        Button listViewButton = findViewById(R.id.list_view_button);
        Button mapViewButton = findViewById(R.id.map_view_button);
        Button filterAllSlotsButton = findViewById(R.id.filter_all_slots);
        Button filterAvailableButton = findViewById(R.id.filter_available);
        Button filterOccupiedButton = findViewById(R.id.filter_occupied);

        LinearLayout listViewContainer = findViewById(R.id.list_view_container);
        LinearLayout mapViewContainer = findViewById(R.id.map_view_container);

        TextView availableCount = findViewById(R.id.available_count);
        TextView occupiedCount = findViewById(R.id.occupied_count);
        TextView reservedCount = findViewById(R.id.reserved_count);

        // Fetch user data from Realtime Database
        mDatabase.child("users").child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    User user = dataSnapshot.getValue(User.class);
                    if (user != null) {
                        runOnUiThread(() -> welcomeTitle.setText(getString(R.string.welcome_message, user.getFullName())));
                    }
                } else {
                    Log.d(TAG, "No such document for user");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.d(TAG, "get failed with ", databaseError.toException());
            }
        });

        // Toolbar setup
        if (topAppBar != null) {
            topAppBar.inflateMenu(R.menu.dashboard_menu);
            topAppBar.setNavigationOnClickListener(v -> Toast.makeText(DashboardActivity.this, "Navigation clicked", Toast.LENGTH_SHORT).show());
            topAppBar.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_notifications) {
                    launchNotificationActivity();
                    return true;
                } else if (id == R.id.action_profile) {
                    launchProfileActivity();
                    return true;
                }
                return false;
            });
        }

        // Card click listeners
        if (profileCard != null) profileCard.setOnClickListener(v -> launchProfileActivity());
        if (notificationsCard != null) notificationsCard.setOnClickListener(v -> launchNotificationActivity());
        if (extendBookingCard != null) extendBookingCard.setOnClickListener(v -> launchExtendBookingActivity());

        // List view setup
        parkingSlotsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        parkingSlotAdapter = new ParkingSlotAdapter(new ArrayList<>());
        parkingSlotsRecyclerView.setAdapter(parkingSlotAdapter);

        // Map view setup
        mapViewRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mapBlockAdapter = new MapBlockAdapter(getApplicationContext(), new ArrayList<>());
        mapViewRecyclerView.setAdapter(mapBlockAdapter);

        fetchUserBooking(currentUser.getUid());
        fetchParkingSlots(availableCount, occupiedCount, reservedCount);
        setupButtonListeners(listViewButton, mapViewButton, filterAllSlotsButton, filterAvailableButton, filterOccupiedButton, listViewContainer, mapViewContainer);
    }

    private void fetchUserBooking(String userId) {
        mDatabase.child("bookings").orderByChild("userId").equalTo(userId).limitToFirst(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            for (DataSnapshot bookingSnapshot : dataSnapshot.getChildren()) {
                                Booking booking = bookingSnapshot.getValue(Booking.class);
                                if (booking != null && "active".equals(booking.getStatus())) {
                                    displayBookingInfo(booking.getSlotId());
                                    break; // Assume one active booking
                                }
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.w(TAG, "Error getting user booking", databaseError.toException());
                    }
                });
    }

    private void displayBookingInfo(String slotId) {
        mDatabase.child("parking_slots").child(slotId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    ParkingSlot slot = dataSnapshot.getValue(ParkingSlot.class);
                    if (slot != null) {
                        currentBookingTitle.setVisibility(View.VISIBLE);
                        currentBookingItem.setVisibility(View.VISIBLE);

                        ImageView carIcon = currentBookingItem.findViewById(R.id.car_icon);
                        TextView slotName = currentBookingItem.findViewById(R.id.slot_name);
                        TextView statusTag = currentBookingItem.findViewById(R.id.status_tag);
                        TextView locationText = currentBookingItem.findViewById(R.id.location_text);
                        TextView typeText = currentBookingItem.findViewById(R.id.type_text);
                        TextView rateText = currentBookingItem.findViewById(R.id.rate_text);
                        Button bookNowButton = currentBookingItem.findViewById(R.id.book_now_button);

                        carIcon.setImageResource(R.drawable.ic_car_icon_red);
                        slotName.setText(slot.getSlotId());
                        statusTag.setText(slot.getStatus());
                        statusTag.setBackgroundResource(R.drawable.bg_status_occupied);
                        statusTag.setTextColor(ContextCompat.getColor(DashboardActivity.this, android.R.color.white));
                        locationText.setText(slot.getLocation());
                        typeText.setText(slot.getType());
                        rateText.setText("₹" + slot.getRate() + "/hr");
                        bookNowButton.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void fetchParkingSlots(TextView availableCount, TextView occupiedCount, TextView reservedCount) {
        mDatabase.child("parking_slots").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                allParkingSlots.clear();
                for (DataSnapshot slotSnapshot : dataSnapshot.getChildren()) {
                    ParkingSlot slot = slotSnapshot.getValue(ParkingSlot.class);
                    if (slot != null && slot.getLocation() != null) { // Prevent crash from null slot or location
                        if ("available".equalsIgnoreCase(slot.getStatus())) {
                            slot.setCarIconResId(R.drawable.ic_car_icon_blue);
                        } else {
                            slot.setCarIconResId(R.drawable.ic_car_icon_red);
                        }
                        allParkingSlots.add(slot);
                    }
                }
                runOnUiThread(() -> {
                    parkingSlotAdapter.updateParkingSlots(allParkingSlots);

                    Map<String, List<ParkingSlot>> blockMap = allParkingSlots.stream()
                            .filter(slot -> slot.getLocation() != null)
                            .collect(Collectors.groupingBy(ParkingSlot::getLocation));
                    mapBlockAdapter.setBlockList(new ArrayList<>(blockMap.entrySet()));

                    updateSummaryCounts(availableCount, occupiedCount, reservedCount);
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.w(TAG, "Listen failed.", databaseError.toException());
            }
        });
    }

    private void updateSummaryCounts(TextView availableCount, TextView occupiedCount, TextView reservedCount) {
        long available = allParkingSlots.stream().filter(p -> "available".equalsIgnoreCase(p.getStatus())).count();
        long occupied = allParkingSlots.stream().filter(p -> "occupied".equalsIgnoreCase(p.getStatus())).count();
        long reserved = allParkingSlots.stream().filter(p -> "reserved".equalsIgnoreCase(p.getStatus())).count();

        if (availableCount != null) availableCount.setText(String.valueOf(available));
        if (occupiedCount != null) occupiedCount.setText(String.valueOf(occupied));
        if (reservedCount != null) reservedCount.setText(String.valueOf(reserved));
    }

    private void launchProfileActivity() {
        startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
    }

    private void launchNotificationActivity() {
        startActivity(new Intent(DashboardActivity.this, NotificationActivity.class));
    }

    private void launchExtendBookingActivity() {
        startActivity(new Intent(DashboardActivity.this, ExtendBookingActivity.class));
    }

    private void setupButtonListeners(Button listViewButton, Button mapViewButton, Button filterAllSlotsButton, Button filterAvailableButton, Button filterOccupiedButton, LinearLayout listViewContainer, LinearLayout mapViewContainer) {
        // View toggle buttons
        if (listViewButton != null && mapViewButton != null && listViewContainer != null && mapViewContainer != null) {
            listViewButton.setOnClickListener(v -> {
                listViewContainer.setVisibility(View.VISIBLE);
                mapViewContainer.setVisibility(View.GONE);
                updateToggleButtonState(listViewButton, mapViewButton, true);
            });

            mapViewButton.setOnClickListener(v -> {
                listViewContainer.setVisibility(View.GONE);
                mapViewContainer.setVisibility(View.VISIBLE);
                updateToggleButtonState(listViewButton, mapViewButton, false);
            });

            // Set initial state for toggle buttons
            updateToggleButtonState(listViewButton, mapViewButton, true);
        }

        // Filter buttons
        if (filterAllSlotsButton != null && filterAvailableButton != null && filterOccupiedButton != null) {
            filterAllSlotsButton.setOnClickListener(v -> {
                setFilterButtonState(filterAllSlotsButton, filterAvailableButton, filterOccupiedButton);
                if (parkingSlotAdapter != null) {
                    parkingSlotAdapter.updateParkingSlots(allParkingSlots);
                }
            });

            filterAvailableButton.setOnClickListener(v -> {
                setFilterButtonState(filterAvailableButton, filterAllSlotsButton, filterOccupiedButton);
                if (parkingSlotAdapter != null) {
                    List<ParkingSlot> availableSlots = allParkingSlots.stream()
                            .filter(slot -> "available".equalsIgnoreCase(slot.getStatus()))
                            .collect(Collectors.toList());
                    parkingSlotAdapter.updateParkingSlots(availableSlots);
                }
            });

            filterOccupiedButton.setOnClickListener(v -> {
                setFilterButtonState(filterOccupiedButton, filterAllSlotsButton, filterAvailableButton);
                if (parkingSlotAdapter != null) {
                    List<ParkingSlot> occupiedSlots = allParkingSlots.stream()
                            .filter(slot -> "occupied".equalsIgnoreCase(slot.getStatus()) || "reserved".equalsIgnoreCase(slot.getStatus()))
                            .collect(Collectors.toList());
                    parkingSlotAdapter.updateParkingSlots(occupiedSlots);
                }
            });

            // Set initial state for filter buttons
            setFilterButtonState(filterAllSlotsButton, filterAvailableButton, filterOccupiedButton);
        }
    }

    private void updateToggleButtonState(Button listViewButton, Button mapViewButton, boolean isListSelected) {
        if (isListSelected) {
            listViewButton.setBackgroundResource(R.drawable.bg_toggle_button_left);
            listViewButton.setTextColor(Color.WHITE);
            mapViewButton.setBackgroundResource(R.drawable.bg_toggle_button_right);
            mapViewButton.setTextColor(Color.BLACK);
        } else {
            listViewButton.setBackgroundResource(R.drawable.bg_toggle_button_right);
            listViewButton.setTextColor(Color.BLACK);
            mapViewButton.setBackgroundResource(R.drawable.bg_toggle_button_left);
            mapViewButton.setTextColor(Color.WHITE);
        }
    }

    private void setFilterButtonState(Button selectedButton, Button otherButton1, Button otherButton2) {
        selectedButton.setBackgroundResource(R.drawable.bg_filter_button_selected);
        selectedButton.setTextColor(Color.WHITE);
        otherButton1.setBackgroundResource(R.drawable.bg_filter_button_unselected);
        otherButton1.setTextColor(Color.BLACK);
        otherButton2.setBackgroundResource(R.drawable.bg_filter_button_unselected);
        otherButton2.setTextColor(Color.BLACK);
    }
}
