package com.example.peerlink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegisterNow = findViewById(R.id.tvRegisterNow);

        String prefillEmail = getIntent().getStringExtra("prefill_email");
        if (!TextUtils.isEmpty(prefillEmail)) {
            etEmail.setText(prefillEmail);
        }

        btnLogin.setOnClickListener(v -> {
            String emailOrName = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (TextUtils.isEmpty(emailOrName)) {
                etEmail.setError("Please enter your email or username");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Please enter your password");
                return;
            }

            if (!dbHelper.validateLogin(emailOrName, password)) {
                etPassword.setError("Invalid credentials or account not registered");
                Toast.makeText(this, "Please register first or check your login details.", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullName = dbHelper.getFullNameByEmailOrName(emailOrName);
            SharedPreferences prefs = getSharedPreferences("peerlink_session", MODE_PRIVATE);
            prefs.edit()
                    .putBoolean("is_logged_in", true)
                    .putString("user_identifier", emailOrName)
                    .putString("user_name", fullName)
                    .apply();

            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("user_name", fullName);
            startActivity(intent);
            finish();
        });

        tvRegisterNow.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Password reset requires a backend/email service.", Toast.LENGTH_SHORT).show());
    }
}