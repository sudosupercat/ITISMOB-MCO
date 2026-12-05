package com.itismob.s03.group5.cinemoto;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etUsername;
    private EditText etEmail;
    private EditText etContactNumber;
    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private Button btnSaveProfile;
    private Button btnUpdatePassword;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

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

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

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

        View scrollView = findViewById(R.id.scrollView);
        if (scrollView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(scrollView, (v, insets) -> {
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), Math.max(ime.bottom, bars.bottom));
                return insets;
            });
        }

        initViews();
        loadUserProfileFromFirestore();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etContactNumber = findViewById(R.id.etContactNumber);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);
    }

    private void loadUserProfileFromFirestore() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            loadUserProfileFromSharedPreferences();
            return;
        }

        String uid = currentUser.getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String firstName = snapshot.getString("firstName");
                        String lastName = snapshot.getString("lastName");
                        String userNameVal = snapshot.getString("userName");
                        if (userNameVal == null || userNameVal.isEmpty()) {
                            userNameVal = snapshot.getString("username");
                        }
                        String email = snapshot.getString("email");
                        if (email == null || email.isEmpty()) {
                            email = currentUser.getEmail();
                        }
                        String contactNumber = snapshot.getString("contactNumber");

                        if (etFirstName != null && firstName != null) etFirstName.setText(firstName);
                        if (etLastName != null && lastName != null) etLastName.setText(lastName);
                        if (etUsername != null && userNameVal != null) etUsername.setText(userNameVal);
                        if (etEmail != null && email != null) etEmail.setText(email);
                        if (etContactNumber != null && contactNumber != null) etContactNumber.setText(contactNumber);
                    } else {
                        loadUserProfileFromSharedPreferences();
                    }
                })
                .addOnFailureListener(e -> loadUserProfileFromSharedPreferences());
    }

    private void loadUserProfileFromSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        if (etFirstName != null) etFirstName.setText(prefs.getString("first_name", ""));
        if (etLastName != null) etLastName.setText(prefs.getString("last_name", ""));
        if (etUsername != null) etUsername.setText(prefs.getString("username", ""));
        if (etEmail != null) etEmail.setText(prefs.getString("email", ""));
        if (etContactNumber != null) etContactNumber.setText(prefs.getString("contact_number", ""));
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> saveUserProfile());
        }

        if (btnUpdatePassword != null) {
            btnUpdatePassword.setOnClickListener(v -> updatePassword());
        }
    }

    private void saveUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String firstName = etFirstName != null ? etFirstName.getText().toString().trim() : "";
        String lastName = etLastName != null ? etLastName.getText().toString().trim() : "";
        String userName = etUsername != null ? etUsername.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String contactNumber = etContactNumber != null ? etContactNumber.getText().toString().trim() : "";

        if (userName.length() > 25) {
            Toast.makeText(this, "Username must be at most 25 characters", Toast.LENGTH_SHORT).show();
            if (btnSaveProfile != null) btnSaveProfile.setEnabled(true);
            return;
        }

        if (btnSaveProfile != null) btnSaveProfile.setEnabled(false);

        // Save locally to SharedPreferences
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("first_name", firstName)
                .putString("last_name", lastName)
                .putString("username", userName)
                .putString("email", email)
                .putString("contact_number", contactNumber)
                .apply();

        if (currentUser != null) {
            String uid = currentUser.getUid();
            Map<String, Object> userData = new HashMap<>();
            userData.put("firstName", firstName);
            userData.put("lastName", lastName);
            userData.put("userName", userName);
            userData.put("email", email);
            userData.put("contactNumber", contactNumber);

            db.collection("users").document(uid)
                    .update(userData)
                    .addOnSuccessListener(unused -> {
                        syncReviewsUsername(uid, userName);
                        if (btnSaveProfile != null) btnSaveProfile.setEnabled(true);
                        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        db.collection("users").document(uid)
                                .set(userData, SetOptions.merge())
                                .addOnSuccessListener(unused2 -> {
                                    syncReviewsUsername(uid, userName);
                                    if (btnSaveProfile != null) btnSaveProfile.setEnabled(true);
                                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e2 -> {
                                    if (btnSaveProfile != null) btnSaveProfile.setEnabled(true);
                                    Toast.makeText(this, "Failed to update profile: " + e2.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    });
        } else {
            if (btnSaveProfile != null) btnSaveProfile.setEnabled(true);
            Toast.makeText(this, "Profile updated locally!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void updatePassword() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            showDialog("Error", "No user logged in");
            return;
        }

        String newPassword = etNewPassword != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(newPassword)) {
            showDialog("Password Error", "Please enter a new password");
            return;
        }

        if (newPassword.length() < 6) {
            showDialog("Password Error", "Password must be at least 6 characters");
            return;
        }

        if (calculatePasswordStrength(newPassword) < 2) {
            showDialog("Weak Password", "Password is too weak. Meet at least 2 rules (e.g., 8+ chars, uppercase/lowercase, number, or special character).");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showDialog("Password Error", "Passwords do not match");
            return;
        }

        if (btnUpdatePassword != null) btnUpdatePassword.setEnabled(false);

        currentUser.updatePassword(newPassword)
                .addOnSuccessListener(aVoid -> {
                    if (btnUpdatePassword != null) btnUpdatePassword.setEnabled(true);
                    showDialog("Success", "Password updated successfully!");
                    if (etNewPassword != null) etNewPassword.setText("");
                    if (etConfirmPassword != null) etConfirmPassword.setText("");
                })
                .addOnFailureListener(e -> {
                    if (btnUpdatePassword != null) btnUpdatePassword.setEnabled(true);
                    showDialog("Password Update Failed", e.getMessage());
                });
    }

    private int calculatePasswordStrength(String password) {
        if (password.length() < 6) {
            return 0;
        }
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*") && password.matches(".*[a-z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[^a-zA-Z0-9].*")) score++;
        return score;
    }

    private void syncReviewsUsername(String uid, String newUserName) {
        if (TextUtils.isEmpty(newUserName)) return;

        db.collection("movie_reviews").whereEqualTo("userId", uid).get()
                .addOnSuccessListener(snapshots -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snapshots) {
                        batch.update(doc.getReference(), "userName", newUserName);
                    }
                    batch.commit();
                });

        db.collection("cinema_reviews").whereEqualTo("userId", uid).get()
                .addOnSuccessListener(snapshots -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snapshots) {
                        batch.update(doc.getReference(), "userName", newUserName);
                    }
                    batch.commit();
                });
    }
}
