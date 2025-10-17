package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    private MaterialToolbar profileToolbar;
    private TextView profileNameText, profileEmailText, profilePhoneText;
    private Button logoutButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        // Specify the database URL
        mDatabase = FirebaseDatabase.getInstance("https://park-easy-1a682-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        profileToolbar = findViewById(R.id.profile_toolbar);
        profileNameText = findViewById(R.id.profile_name_text);
        profileEmailText = findViewById(R.id.profile_email_text);
        profilePhoneText = findViewById(R.id.profile_phone_text);
        logoutButton = findViewById(R.id.logout_button);

        profileToolbar.setNavigationOnClickListener(v -> finish());

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "Current user: " + currentUser.getUid());
            mDatabase.child("users").child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        Log.d(TAG, "Data snapshot exists");
                        User user = dataSnapshot.getValue(User.class);
                        if (user != null) {
                            Log.d(TAG, "User found: " + user.getFullName() + ", " + user.getEmail() + ", " + user.getPhone());
                            profileNameText.setText(user.getFullName());
                            profileEmailText.setText(user.getEmail());
                            profilePhoneText.setText(user.getPhone());
                        } else {
                            Log.d(TAG, "User is null");
                        }
                    } else {
                        Log.d(TAG, "No such document");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.d(TAG, "get failed with ", databaseError.toException());
                }
            });
        } else {
            Log.d(TAG, "Current user is null");
        }

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(ProfileActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, SignInActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
