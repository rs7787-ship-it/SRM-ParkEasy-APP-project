package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class UserDetailsActivity extends AppCompatActivity {

    private static final String TAG = "UserDetailsActivity";

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details);

        // Specify the database URL
        mDatabase = FirebaseDatabase.getInstance("https://park-easy-1a682-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        mAuth = FirebaseAuth.getInstance();

        TextInputLayout fullNameInputLayout = findViewById(R.id.full_name_input_layout_details);
        TextInputEditText fullNameEditText = (TextInputEditText) fullNameInputLayout.getEditText();

        TextInputLayout emailInputLayout = findViewById(R.id.email_input_layout_details);
        TextInputEditText emailEditText = (TextInputEditText) emailInputLayout.getEditText();

        Button saveDetailsButton = findViewById(R.id.save_details_button);

        saveDetailsButton.setOnClickListener(v -> {
            String fullName = fullNameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                String phone = currentUser.getPhoneNumber();

                Map<String, Object> user = new HashMap<>();
                user.put("fullName", fullName);
                user.put("email", email);
                user.put("phone", phone);

                mDatabase.child("users").child(userId)
                        .setValue(user)
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "User details successfully written!");
                            Intent intent = new Intent(UserDetailsActivity.this, DashboardActivity.class);
                            startActivity(intent);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Log.w(TAG, "Error writing document", e);
                            Toast.makeText(UserDetailsActivity.this, "Failed to save details.", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}
