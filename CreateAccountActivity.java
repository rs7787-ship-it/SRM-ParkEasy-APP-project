package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class CreateAccountActivity extends AppCompatActivity {

    private static final String TAG = "CreateAccountActivity";

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        mAuth = FirebaseAuth.getInstance();
        // Specify the database URL
        mDatabase = FirebaseDatabase.getInstance("https://park-easy-1a682-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        TextInputLayout fullNameInputLayout = findViewById(R.id.full_name_input_layout);
        TextInputEditText fullNameEditText = (TextInputEditText) fullNameInputLayout.getEditText();

        TextInputLayout emailInputLayout = findViewById(R.id.email_input_layout);
        TextInputEditText emailEditText = (TextInputEditText) emailInputLayout.getEditText();

        TextInputLayout phoneInputLayout = findViewById(R.id.phone_number_input_layout);
        TextInputEditText phoneEditText = (TextInputEditText) phoneInputLayout.getEditText();

        TextInputLayout passwordInputLayout = findViewById(R.id.password_input_layout);
        TextInputEditText passwordEditText = (TextInputEditText) passwordInputLayout.getEditText();

        Button createAccountButton = findViewById(R.id.create_account_button);
        createAccountButton.setOnClickListener(v -> {
            final String fullName = fullNameEditText.getText() != null ? fullNameEditText.getText().toString().trim() : "";
            final String email = emailEditText.getText() != null ? emailEditText.getText().toString().trim() : "";
            final String phone = phoneEditText.getText() != null ? phoneEditText.getText().toString().trim() : "";
            final String password = passwordEditText.getText() != null ? passwordEditText.getText().toString().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                            Log.d(TAG, "createUserWithEmail:success");
                            String userId = mAuth.getCurrentUser().getUid();
                            // Store user data in Realtime Database
                            Map<String, Object> user = new HashMap<>();
                            user.put("fullName", fullName);
                            user.put("email", email);
                            user.put("phone", phone);

                            mDatabase.child("users").child(userId).setValue(user)
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d(TAG, "User data successfully written to Realtime Database!");
                                        // Create a dummy booking in Realtime Database
                                        Map<String, Object> booking = new HashMap<>();
                                        booking.put("slotId", "A1");
                                        booking.put("userId", userId);
                                        booking.put("startTime", System.currentTimeMillis());
                                        booking.put("endTime", System.currentTimeMillis() + 3600 * 1000); // 1 hour later
                                        booking.put("status", "active");

                                        String bookingId = mDatabase.child("bookings").push().getKey();
                                        if (bookingId != null) {
                                            mDatabase.child("bookings").child(bookingId).setValue(booking)
                                                    .addOnSuccessListener(aVoid1 -> {
                                                        Log.d(TAG, "Dummy booking created with ID: " + bookingId);
                                                        // Navigate to Dashboard
                                                        Intent intent = new Intent(CreateAccountActivity.this, DashboardActivity.class);
                                                        startActivity(intent);
                                                        finish();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        Log.w(TAG, "Error creating dummy booking", e);
                                                        // Still proceed to dashboard
                                                        Intent intent = new Intent(CreateAccountActivity.this, DashboardActivity.class);
                                                        startActivity(intent);
                                                        finish();
                                                    });
                                        } else {
                                            // Could not get bookingId, still navigate
                                            Intent intent = new Intent(CreateAccountActivity.this, DashboardActivity.class);
                                            startActivity(intent);
                                            finish();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.w(TAG, "Error writing user data to Realtime Database", e);
                                        Toast.makeText(CreateAccountActivity.this, "Account created, but failed to save details.", Toast.LENGTH_LONG).show();
                                        startActivity(new Intent(CreateAccountActivity.this, SignInActivity.class));
                                        finish();
                                    });
                        } else {
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            Toast.makeText(CreateAccountActivity.this, "Authentication failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        findViewById(R.id.sign_in_link).setOnClickListener(v -> 
            startActivity(new Intent(CreateAccountActivity.this, SignInActivity.class)));
    }
}
