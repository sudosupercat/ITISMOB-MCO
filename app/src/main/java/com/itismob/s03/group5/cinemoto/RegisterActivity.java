package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etInfo1, etInfo2, etInfo3, etInfo4, etInfo5, etInfo6;
    private TextView tvInfo1Error, tvInfo2Error, tvInfo3Error, tvInfo4Error, tvInfo5Error, tvInfo6Error;
    private Button btnSignUp;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etInfo1 = findViewById(R.id.etInfo1);
        etInfo2 = findViewById(R.id.etInfo2);
        etInfo3 = findViewById(R.id.etInfo3);
        etInfo4 = findViewById(R.id.etInfo4);
        etInfo5 = findViewById(R.id.etInfo5);
        etInfo6 = findViewById(R.id.etInfo6);

        tvInfo1Error = findViewById(R.id.tvInfo1Error);
        tvInfo2Error = findViewById(R.id.tvInfo2Error);
        tvInfo3Error = findViewById(R.id.tvInfo3Error);
        tvInfo4Error = findViewById(R.id.tvInfo4Error);
        tvInfo5Error = findViewById(R.id.tvInfo5Error);
        tvInfo6Error = findViewById(R.id.tvInfo6Error);

        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        clearErrors();

        String firstName = etInfo1.getText().toString().trim();
        String lastName = etInfo2.getText().toString().trim();
        String userName = etInfo3.getText().toString().trim();
        String contactNumber = etInfo4.getText().toString().trim();
        String email = etInfo5.getText().toString().trim();
        String password = etInfo6.getText().toString();

        boolean hasError = false;

        if (TextUtils.isEmpty(firstName)) {
            tvInfo1Error.setText("Please enter your first name");
            tvInfo1Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(lastName)) {
            tvInfo2Error.setText("Please enter your last name");
            tvInfo2Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(userName)) {
            tvInfo3Error.setText("Please enter a username");
            tvInfo3Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (userName.contains("@") || userName.contains(" ")) {
            tvInfo3Error.setText("Username cannot contain '@' or spaces");
            tvInfo3Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(contactNumber)) {
            tvInfo4Error.setText("Please enter your contact number");
            tvInfo4Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(email)) {
            tvInfo5Error.setText("Please enter your email");
            tvInfo5Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tvInfo5Error.setText("Enter a valid email address");
            tvInfo5Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(password)) {
            tvInfo6Error.setText("Please enter a password");
            tvInfo6Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (password.length() < 6) {
            tvInfo6Error.setText("Password must be at least 6 characters");
            tvInfo6Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (hasError) {
            return;
        }

        btnSignUp.setEnabled(false);

        // 1. Check if userName is already taken in Firestore
        db.collection("users")
                .whereEqualTo("userName", userName)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        btnSignUp.setEnabled(true);
                        tvInfo3Error.setText("Username is already taken");
                        tvInfo3Error.setVisibility(View.VISIBLE);
                        return;
                    }

                    // 2. Create Firebase Auth account
                    mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnSuccessListener(authResult -> {
                                if (authResult.getUser() == null) return;
                                String uid = authResult.getUser().getUid();

                                Map<String, Object> userData = new HashMap<>();
                                userData.put("firstName", firstName);
                                userData.put("lastName", lastName);
                                userData.put("userName", userName);
                                userData.put("contactNumber", contactNumber);
                                userData.put("email", email);
                                userData.put("profilePicture", "");

                                // 3. Save profile document in users/{uid}
                                db.collection("users").document(uid)
                                        .set(userData)
                                        .addOnSuccessListener(unused -> {
                                            SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                                            prefs.edit()
                                                    .putBoolean("is_logged_in", true)
                                                    .putString("username", userName)
                                                    .apply();

                                            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                                            Intent intent = new Intent(RegisterActivity.this, MovieListActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            btnSignUp.setEnabled(true);
                                            Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                btnSignUp.setEnabled(true);
                                Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnSignUp.setEnabled(true);
                    Toast.makeText(this, "Error checking username: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearErrors() {
        tvInfo1Error.setVisibility(View.GONE);
        tvInfo2Error.setVisibility(View.GONE);
        tvInfo3Error.setVisibility(View.GONE);
        tvInfo4Error.setVisibility(View.GONE);
        tvInfo5Error.setVisibility(View.GONE);
        tvInfo6Error.setVisibility(View.GONE);
    }
}