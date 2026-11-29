package com.itismob.s03.group5.cinemoto;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText etInfo1, etInfo2, etInfo3, etInfo4, etInfo5;
    private TextView tvInfo1Error, tvInfo2Error, tvInfo3Error, tvInfo4Error, tvInfo5Error;
    private Button btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etInfo1 = findViewById(R.id.etInfo1); // First Name
        etInfo2 = findViewById(R.id.etInfo2); // Last Name
        etInfo3 = findViewById(R.id.etInfo3); // Contact Number
        etInfo4 = findViewById(R.id.etInfo4); // Email
        etInfo5 = findViewById(R.id.etInfo5); // Password

        tvInfo1Error = findViewById(R.id.tvInfo1Error);
        tvInfo2Error = findViewById(R.id.tvInfo2Error);
        tvInfo3Error = findViewById(R.id.tvInfo3Error);
        tvInfo4Error = findViewById(R.id.tvInfo4Error);
        tvInfo5Error = findViewById(R.id.tvInfo5Error);

        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> validateAndRegister());
    }

    private void validateAndRegister() {
        String firstName = etInfo1.getText().toString().trim();
        String lastName = etInfo2.getText().toString().trim();
        String contactNumber = etInfo3.getText().toString().trim();
        String email = etInfo4.getText().toString().trim();
        String password = etInfo5.getText().toString().trim();

        boolean hasError = false;

        if (firstName.isEmpty()) {
            setFieldError(etInfo1, tvInfo1Error, "Please enter your first name.");
            hasError = true;
        } else {
            clearFieldError(etInfo1, tvInfo1Error);
        }

        if (lastName.isEmpty()) {
            setFieldError(etInfo2, tvInfo2Error, "Please enter your last name.");
            hasError = true;
        } else {
            clearFieldError(etInfo2, tvInfo2Error);
        }

        if (contactNumber.isEmpty()) {
            setFieldError(etInfo3, tvInfo3Error, "Please enter your contact number.");
            hasError = true;
        } else if (!contactNumber.matches("^(09|\\+639)\\d{9}$")) {
            setFieldError(etInfo3, tvInfo3Error, "Enter a valid PH number (e.g., 09123456789).");
            hasError = true;
        } else {
            clearFieldError(etInfo3, tvInfo3Error);
        }

        if (email.isEmpty()) {
            setFieldError(etInfo4, tvInfo4Error, "Please enter your email address.");
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setFieldError(etInfo4, tvInfo4Error, "Please enter a valid email address.");
            hasError = true;
        } else {
            clearFieldError(etInfo4, tvInfo4Error);
        }

        if (password.isEmpty()) {
            setFieldError(etInfo5, tvInfo5Error, "Please enter a password.");
            hasError = true;
        } else if (password.length() < 6) {
            setFieldError(etInfo5, tvInfo5Error, "Password must be at least 6 characters.");
            hasError = true;
        } else {
            clearFieldError(etInfo5, tvInfo5Error);
        }

        if (hasError) return;

        btnSignUp.setEnabled(false);
        btnSignUp.setText("Signing up...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        saveUserProfile(mAuth.getCurrentUser(), firstName, lastName, contactNumber, email);
                    } else {
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Sign Up");

                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                            setFieldError(etInfo4, tvInfo4Error, "This email is already registered.");
                        } else {
                            String msg = task.getException() != null ? task.getException().getMessage() : "Registration failed.";
                            Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserProfile(FirebaseUser user, String firstName, String lastName, String contactNumber, String email) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("firstName", firstName);
        userMap.put("lastName", lastName);
        userMap.put("contactNumber", contactNumber);
        userMap.put("email", email);
        userMap.put("profilePicture", "");

        db.collection("users").document(user.getUid())
                .set(userMap)
                .addOnSuccessListener(unused -> {
                    user.sendEmailVerification()
                            .addOnCompleteListener(verifyTask -> {
                                mAuth.signOut();
                                if (verifyTask.isSuccessful()) {
                                    Toast.makeText(RegisterActivity.this,
                                            "Verification email sent! Please check your inbox before logging in.",
                                            Toast.LENGTH_LONG).show();
                                } else {
                                    Toast.makeText(RegisterActivity.this,
                                            "Account created, but failed to send verification email.",
                                            Toast.LENGTH_LONG).show();
                                }
                                finish();
                            });
                })
                .addOnFailureListener(e -> {
                    btnSignUp.setEnabled(true);
                    btnSignUp.setText("Sign Up");
                    Toast.makeText(RegisterActivity.this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setFieldError(EditText field, TextView errorView, String message) {
        field.setBackgroundResource(R.drawable.edittext_border_error);
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    private void clearFieldError(EditText field, TextView errorView) {
        field.setBackgroundResource(R.drawable.edittext_border);
        errorView.setVisibility(View.GONE);
    }
}