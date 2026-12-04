package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmailOrUsername, etPassword;
    private TextView tvEmailOrUsernameError, tvPasswordError, tvForgotPassword, tvGoToRegister;
    private Button btnLogin;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);



        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmailOrUsername = findViewById(R.id.etEmailOrUsername);
        etPassword = findViewById(R.id.etPassword);
        tvEmailOrUsernameError = findViewById(R.id.tvEmailOrUsernameError);
        tvPasswordError = findViewById(R.id.tvPasswordError);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v ->
                    startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
        }

        btnLogin.setOnClickListener(v -> loginUser());

        if (tvGoToRegister != null) {
            tvGoToRegister.setOnClickListener(v ->
                    startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        }
    }

    private void loginUser() {
        clearErrors();

        String identifier = etEmailOrUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        boolean hasError = false;

        if (TextUtils.isEmpty(identifier)) {
            tvEmailOrUsernameError.setText("Please enter your email or username");
            tvEmailOrUsernameError.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(password)) {
            tvPasswordError.setText("Please enter your password");
            tvPasswordError.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (hasError) {
            return;
        }

        btnLogin.setEnabled(false);

        if (identifier.contains("@")) {
            // Input is an email address -> authenticate directly
            signInWithEmail(identifier, password);
        } else {
            // Input is a userName -> resolve email from Firestore first
            db.collection("users")
                    .whereEqualTo("userName", identifier)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (querySnapshot.isEmpty()) {
                            btnLogin.setEnabled(true);
                            tvEmailOrUsernameError.setText("Username not found");
                            tvEmailOrUsernameError.setVisibility(View.VISIBLE);
                            return;
                        }

                        DocumentSnapshot userDoc = querySnapshot.getDocuments().get(0);
                        String email = userDoc.getString("email");
                        if (email != null && !email.isEmpty()) {
                            signInWithEmail(email, password);
                        } else {
                            btnLogin.setEnabled(true);
                            tvEmailOrUsernameError.setText("No email linked to this username");
                            tvEmailOrUsernameError.setVisibility(View.VISIBLE);
                        }
                    })
                    .addOnFailureListener(e -> {
                        btnLogin.setEnabled(true);
                        Toast.makeText(this, "Login lookup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void signInWithEmail(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    if (authResult.getUser() == null) return;
                    String uid = authResult.getUser().getUid();

                    db.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                String userName = doc.getString("userName");
                                if (userName == null || userName.isEmpty()) {
                                    userName = doc.getString("firstName");
                                }

                                SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                                prefs.edit()
                                        .putBoolean("is_logged_in", true)
                                        .putString("username", userName != null ? userName : "User")
                                        .apply();

                                Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
                                goToMovieList();
                            })
                            .addOnFailureListener(e -> {
                                SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                                prefs.edit().putBoolean("is_logged_in", true).apply();
                                goToMovieList();
                            });
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    tvPasswordError.setText("Invalid email/username or password");
                    tvPasswordError.setVisibility(View.VISIBLE);
                });
    }

    private void goToMovieList() {
        Intent intent = new Intent(LoginActivity.this, MovieListActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void clearErrors() {
        tvEmailOrUsernameError.setVisibility(View.GONE);
        tvPasswordError.setVisibility(View.GONE);
    }
}
