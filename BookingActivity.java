package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

public class BookingActivity extends AppCompatActivity {

    private MaterialToolbar bookingToolbar;
    private TextInputLayout durationInputLayout;
    private TextInputEditText durationEditText;
    private TextView totalAmountText, totalAmountCalculation;
    private Button cancelButton, proceedToPaymentButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Initialize views
        bookingToolbar = findViewById(R.id.booking_toolbar);
        durationInputLayout = findViewById(R.id.duration_input_layout);
        durationEditText = (TextInputEditText) durationInputLayout.getEditText();
        totalAmountText = findViewById(R.id.total_amount_text);
        totalAmountCalculation = findViewById(R.id.total_amount_calculation);
        cancelButton = findViewById(R.id.cancel_button);
        proceedToPaymentButton = findViewById(R.id.proceed_to_payment_button);

        bookingToolbar.setNavigationOnClickListener(v -> finish());

        // Retrieve data from intent
        Intent intent = getIntent();
        String slotNameStr = intent.getStringExtra("slotName");
        String slotLocation = intent.getStringExtra("slotLocation");
        String slotType = intent.getStringExtra("slotType");
        String slotRate = intent.getStringExtra("slotRate");
        String slotStatus = intent.getStringExtra("slotStatus");

        // Populate the parking slot item
        View parkingSlotItem = findViewById(R.id.parking_slot_item);
        ImageView carIcon = parkingSlotItem.findViewById(R.id.car_icon);
        TextView slotName = parkingSlotItem.findViewById(R.id.slot_name);
        TextView statusTag = parkingSlotItem.findViewById(R.id.status_tag);
        TextView locationText = parkingSlotItem.findViewById(R.id.location_text);
        TextView typeText = parkingSlotItem.findViewById(R.id.type_text);
        TextView rateText = parkingSlotItem.findViewById(R.id.rate_text);
        Button bookNowButton = parkingSlotItem.findViewById(R.id.book_now_button);

        slotName.setText(slotNameStr);
        locationText.setText(slotLocation);
        typeText.setText(slotType);
        rateText.setText(slotRate);
        statusTag.setText(slotStatus);

        if (slotStatus != null) {
            switch (slotStatus.toLowerCase()) {
                case "available":
                    statusTag.setBackgroundResource(R.drawable.bg_status_available);
                    carIcon.setImageResource(R.drawable.ic_car_icon_blue);
                    break;
                case "occupied":
                    statusTag.setBackgroundResource(R.drawable.bg_status_occupied);
                    carIcon.setImageResource(R.drawable.ic_car_icon_red);
                    break;
                case "reserved":
                    statusTag.setBackgroundResource(R.drawable.bg_status_reserved);
                    break;
            }
        }

        bookNowButton.setVisibility(View.GONE);

        // Add TextWatcher to durationEditText to calculate total amount
        durationEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotalAmount(s.toString(), slotRate);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Set initial calculation
        calculateTotalAmount(durationEditText.getText().toString(), slotRate);

        // Set OnClickListeners for buttons
        cancelButton.setOnClickListener(v -> finish());

        proceedToPaymentButton.setOnClickListener(v -> {
            Intent paymentIntent = new Intent(BookingActivity.this, PaymentActivity.class);
            paymentIntent.putExtra("totalAmount", totalAmountText.getText().toString());
            startActivity(paymentIntent);
        });
    }

    private void calculateTotalAmount(String durationStr, String rateStr) {
        if (durationStr.isEmpty() || rateStr == null) {
            totalAmountText.setText("₹ 0");
            totalAmountCalculation.setText("");
            return;
        }

        try {
            int duration = Integer.parseInt(durationStr);
            // Extract the numeric part of the rate string (e.g., "₹20/hr" -> 20)
            int rate = Integer.parseInt(rateStr.replaceAll("[^0-9]", ""));
            int total = duration * rate;

            totalAmountText.setText("₹ " + total);
            totalAmountCalculation.setText(duration + " hours x " + rateStr);
        } catch (NumberFormatException e) {
            // Handle cases where parsing might fail
            totalAmountText.setText("₹ 0");
            totalAmountCalculation.setText("Invalid input");
        }
    }
}
