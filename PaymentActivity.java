package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class PaymentActivity extends AppCompatActivity {

    private MaterialToolbar paymentToolbar;
    private TextView totalAmountDisplay;
    private Button payNowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        paymentToolbar = findViewById(R.id.payment_toolbar);
        totalAmountDisplay = findViewById(R.id.total_amount_display);
        payNowButton = findViewById(R.id.pay_now_button);

        // Handle back navigation
        paymentToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Retrieve and display the total amount
        if (getIntent().hasExtra("totalAmount")) {
            String totalAmount = getIntent().getStringExtra("totalAmount");
            totalAmountDisplay.setText("Total: " + totalAmount);
        }

        // Handle pay now button click
        payNowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PaymentActivity.this, "Payment successful!", Toast.LENGTH_SHORT).show();
                // Navigate back to the dashboard
                Intent intent = new Intent(PaymentActivity.this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
