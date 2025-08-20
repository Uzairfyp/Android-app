package com.example.practise;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class activity_signin extends AppCompatActivity {

    TextInputEditText etEmail, etPassword;
    Button btnSignin;
    TextView tvGotoSignup;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignin = findViewById(R.id.btnSignin);
        tvGotoSignup = findViewById(R.id.tvGotoSignup);

        // Initialize database & session
        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        // Sign In button click
        btnSignin.setOnClickListener(v -> validateInput());

        // Switch to Sign Up
        tvGotoSignup.setOnClickListener(v -> {
            startActivity(new Intent(activity_signin.this, activity_signup.class));
            finish();
        });
    }

    private void validateInput() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Check with SQLite database & create session
        if (db.checkUser(email, password)) {
            // ✅ Get username from database
            String username = db.getUsernameByEmail(email);

            // Save login state with email & username
            session.createLoginSession(email, username);

            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(activity_signin.this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }
}
