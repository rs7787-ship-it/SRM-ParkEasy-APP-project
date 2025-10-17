package com.example.park_easy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Upload the dummy data to Firebase
        DummyData.uploadDummyData();

        Button getStartedButton = findViewById(R.id.button);
        getStartedButton.setOnClickListener(v -> {
            // Navigate to the CreateAccountActivity
            Intent intent = new Intent(MainActivity.this, CreateAccountActivity.class);
            startActivity(intent);
        });

        Button signInButton = findViewById(R.id.button2);
        signInButton.setOnClickListener(v -> {
            // Navigate to the SignInActivity
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            startActivity(intent);
        });
    }
}
