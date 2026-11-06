package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        TextView tvUsernameError = findViewById(R.id.tvUsernameError);
        TextView tvPasswordError = findViewById(R.id.tvPasswordError);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);
        Button btnLogin = findViewById(R.id.btnLogin);

        tvForgotPassword.setPaintFlags(tvForgotPassword.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvGoToRegister.setPaintFlags(tvGoToRegister.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvGoToRegister.setOnClickListener(v -> {
            // 1c. Redirects to Register Screen
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            boolean hasError = false;

            // 1a. Check for missing information (username)[cite: 10]
            if (username.isEmpty()) {
                etUsername.setBackgroundResource(R.drawable.edittext_border_error);
                tvUsernameError.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etUsername.setBackgroundResource(R.drawable.edittext_border);
                tvUsernameError.setVisibility(View.GONE);
            }

            // 1a. Check for missing information (password)[cite: 10]
            if (password.isEmpty()) {
                etPassword.setBackgroundResource(R.drawable.edittext_border_error);
                tvPasswordError.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etPassword.setBackgroundResource(R.drawable.edittext_border);
                tvPasswordError.setVisibility(View.GONE);
            }

            if (hasError) return;

            // Simulated Authentication
            if (username.equals("admin") && password.equals("password")) {
                SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                prefs.edit().putBoolean("is_logged_in", true).apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                Toast.makeText(this, "Redirecting to View Movie List...", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(LoginActivity.this, "Sign in failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
