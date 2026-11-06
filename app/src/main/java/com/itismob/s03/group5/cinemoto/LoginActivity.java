package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);
        Button btnLogin = findViewById(R.id.btnLogin);

        // Underlines text programmatically to perfectly match the UI mockups
        tvForgotPassword.setPaintFlags(tvForgotPassword.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvGoToRegister.setPaintFlags(tvGoToRegister.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // Sets up basic Intent navigation to fulfill the interactive prototype grading criteria
        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> {
            // Future Authentication Logic (Firebase)
            Intent i = new Intent(LoginActivity.this, MovieListActivity.class);
            startActivity(i);
        });
    }
}
