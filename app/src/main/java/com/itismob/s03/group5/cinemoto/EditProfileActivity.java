package com.itismob.s03.group5.cinemoto;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class EditProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etUsername;
    private EditText etEmail;
    private EditText etContactNumber;
    private EditText etPassword;
    private Button btnSaveProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(true);
        }

        setContentView(R.layout.activity_profile_edit);

        View headerView = findViewById(R.id.header);
        if (headerView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(headerView, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        v.getPaddingLeft(),
                        bars.top,
                        v.getPaddingRight(),
                        v.getPaddingBottom()
                );
                return insets;
            });
        }

        initViews();
        loadUserProfile();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etContactNumber = findViewById(R.id.etContactNumber);
        etPassword = findViewById(R.id.etPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
    }

    private void loadUserProfile() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        if (etFirstName != null) etFirstName.setText(prefs.getString("first_name", ""));
        if (etLastName != null) etLastName.setText(prefs.getString("last_name", ""));
        if (etUsername != null) etUsername.setText(prefs.getString("username", "user123"));
        if (etEmail != null) etEmail.setText(prefs.getString("email", "user@example.com"));
        if (etContactNumber != null) etContactNumber.setText(prefs.getString("contact_number", ""));
        if (etPassword != null) etPassword.setText(prefs.getString("password", ""));
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> {
                saveUserProfile();
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    private void saveUserProfile() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        if (etFirstName != null) editor.putString("first_name", etFirstName.getText().toString().trim());
        if (etLastName != null) editor.putString("last_name", etLastName.getText().toString().trim());
        if (etUsername != null) editor.putString("username", etUsername.getText().toString().trim());
        if (etEmail != null) editor.putString("email", etEmail.getText().toString().trim());
        if (etContactNumber != null) editor.putString("contact_number", etContactNumber.getText().toString().trim());
        if (etPassword != null) editor.putString("password", etPassword.getText().toString().trim());

        editor.apply();
    }
}