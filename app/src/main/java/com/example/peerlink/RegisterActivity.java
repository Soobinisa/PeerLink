package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RegisterActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        EditText etFullName = findViewById(R.id.etFullName);
        EditText etRegEmail = findViewById(R.id.etRegEmail);
        EditText etRegPassword = findViewById(R.id.etRegPassword);
        EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etFullName.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String password = etRegPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (TextUtils.isEmpty(name)) {
                etFullName.setError("Please enter your full name");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etRegEmail.setError("Please enter your email");
                return;
            }
            if (password.length() < 6) {
                etRegPassword.setError("Password must be at least 6 characters");
                return;
            }
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            if (dbHelper.emailExists(email)) {
                etRegEmail.setError("This email is already registered");
                return;
            }

            boolean created = dbHelper.registerUser(name, email, password);
            if (!created) {
                Toast.makeText(this, "Could not create account. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("prefill_email", email);
            startActivity(intent);
            finish();
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }
}