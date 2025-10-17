package com.example.park_easy;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ExtendBookingActivity extends AppCompatActivity {

    private MaterialToolbar extendBookingToolbar;
    private TextInputEditText extendDurationEditText;
    private Button confirmExtensionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_extend_booking);

        extendBookingToolbar = findViewById(R.id.extend_booking_toolbar);
        TextInputLayout extendDurationInputLayout = findViewById(R.id.extend_duration_input_layout);
        extendDurationEditText = (TextInputEditText) extendDurationInputLayout.getEditText();
        confirmExtensionButton = findViewById(R.id.confirm_extension_button);

        // Handle back navigation
        extendBookingToolbar.setNavigationOnClickListener(v -> finish());

        // Dummy data for the parking slot
        View parkingSlotItem = findViewById(R.id.parking_slot_item);
        ImageView carIcon = parkingSlotItem.findViewById(R.id.car_icon);
        TextView slotName = parkingSlotItem.findViewById(R.id.slot_name);
        TextView statusTag = parkingSlotItem.findViewById(R.id.status_tag);
        TextView locationText = parkingSlotItem.findViewById(R.id.location_text);
        TextView typeText = parkingSlotItem.findViewById(R.id.type_text);
        TextView rateText = parkingSlotItem.findViewById(R.id.rate_text);
        Button bookNowButton = parkingSlotItem.findViewById(R.id.book_now_button);

        carIcon.setImageResource(R.drawable.ic_car_icon_red);
        slotName.setText("A1");
        statusTag.setText("occupied");
        statusTag.setBackgroundResource(R.drawable.bg_status_occupied);
        statusTag.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        locationText.setText("Block A - Floor 1");
        typeText.setText("Standard");
        rateText.setText("₹20/hr");
        bookNowButton.setVisibility(View.GONE);

        // Handle confirm button click
        confirmExtensionButton.setOnClickListener(v -> {
            String duration = extendDurationEditText.getText().toString();
            if (!duration.isEmpty()) {
                Toast.makeText(ExtendBookingActivity.this, "Booking extended by " + duration + " hours", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(ExtendBookingActivity.this, "Please enter a duration", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
