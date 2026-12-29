package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200L;

    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private FirebaseAuth mAuth;
    private Runnable navigationRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        mAuth = FirebaseAuth.getInstance();

        navigationRunnable = this::routeFromSession;
        splashHandler.postDelayed(navigationRunnable, SPLASH_DELAY_MS);
    }

    private void routeFromSession() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        Class<?> targetActivity = (currentUser != null) ? HomeActivity.class : LoginActivity.class;

        Intent intent = new Intent(SplashActivity.this, targetActivity);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        splashHandler.removeCallbacks(navigationRunnable);
        super.onDestroy();
    }
}