package com.example.practise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class activity_signup extends AppCompatActivity {

    EditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    Button signupBtn;
    TextView gotoSignin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Match IDs with XML
        nameInput = findViewById(R.id.etName);
        emailInput = findViewById(R.id.etEmail);
        passwordInput = findViewById(R.id.etPassword);
        confirmPasswordInput = findViewById(R.id.etConfirmPassword);
        signupBtn = findViewById(R.id.btnSignup);
        gotoSignin = findViewById(R.id.tvGotoSignin);

        db = new DatabaseHelper(this);

        signupBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            // ✅ Validation
            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "All fields required!", Toast.LENGTH_SHORT).show();
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email!", Toast.LENGTH_SHORT).show();
            } else if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show();
            } else if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            } else if (db.checkEmail(email)) {
                Toast.makeText(this, "Email already registered!", Toast.LENGTH_SHORT).show();
            } else {
                boolean inserted = db.insertUser(name, email, password);
                if (inserted) {
                    Toast.makeText(this, "SignUp Successful!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, activity_signin.class));
                    finish();
                } else {
                    Toast.makeText(this, "Error! Try Again", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Go to Sign In screen
        gotoSignin.setOnClickListener(v -> {
            startActivity(new Intent(this, activity_signin.class));
            finish();
        });
    }
}
