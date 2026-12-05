package com.itismob.s03.group5.cinemoto;

import android.widget.ImageButton;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import android.view.ViewGroup;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etInfo1, etInfo2, etInfo3, etInfo4, etInfo5, etInfo6, etInfo7;
    private TextView tvInfo1Error, tvInfo2Error, tvInfo3Error, tvInfo4Error, tvInfo5Error, tvInfo6Error, tvInfo7Error;
    private LinearLayout layoutPasswordStrength;
    private ProgressBar pbPasswordStrength;
    private TextView tvPasswordStrength;
    private TextView tvRuleLength, tvRuleCase, tvRuleNumber, tvRuleSpecial;
    private Button btnSignUp;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private boolean isUpdatingContact = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EdgeToEdge.enable(this);

        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(true);
        }

        ViewGroup rootScroll = (ViewGroup) ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(rootScroll, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etInfo1 = findViewById(R.id.etInfo1);
        etInfo2 = findViewById(R.id.etInfo2);
        etInfo3 = findViewById(R.id.etInfo3);
        etInfo4 = findViewById(R.id.etInfo4);
        etInfo5 = findViewById(R.id.etInfo5);
        etInfo6 = findViewById(R.id.etInfo6);
        etInfo7 = findViewById(R.id.etInfo7);

        tvInfo1Error = findViewById(R.id.tvInfo1Error);
        tvInfo2Error = findViewById(R.id.tvInfo2Error);
        tvInfo3Error = findViewById(R.id.tvInfo3Error);
        tvInfo4Error = findViewById(R.id.tvInfo4Error);
        tvInfo5Error = findViewById(R.id.tvInfo5Error);
        tvInfo6Error = findViewById(R.id.tvInfo6Error);
        tvInfo7Error = findViewById(R.id.tvInfo7Error);

        layoutPasswordStrength = findViewById(R.id.layoutPasswordStrength);
        pbPasswordStrength = findViewById(R.id.pbPasswordStrength);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);

        tvRuleLength = findViewById(R.id.tvRuleLength);
        tvRuleCase = findViewById(R.id.tvRuleCase);
        tvRuleNumber = findViewById(R.id.tvRuleNumber);
        tvRuleSpecial = findViewById(R.id.tvRuleSpecial);

        btnSignUp = findViewById(R.id.btnSignUp);

        setupUsernameWatcher();
        setupContactNumberWatcher();
        setupPasswordWatchers();
        btnSignUp.setOnClickListener(v -> registerUser());

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void setupUsernameWatcher() {
        etInfo3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvInfo3Error.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupContactNumberWatcher() {
        if (!etInfo4.getText().toString().startsWith("09")) {
            etInfo4.setText("09");
        }
        etInfo4.setSelection(etInfo4.getText().length());

        etInfo4.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && etInfo4.getSelectionStart() < 2) {
                etInfo4.setSelection(etInfo4.getText().length());
            }
        });

        etInfo4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvInfo4Error.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingContact) return;
                String current = s.toString();
                if (!current.startsWith("09")) {
                    isUpdatingContact = true;
                    String digitsOnly = current.replaceAll("[^0-9]", "");
                    if (digitsOnly.startsWith("0")) {
                        digitsOnly = digitsOnly.substring(1);
                    }
                    String fixed = "09" + digitsOnly;
                    if (fixed.length() > 11) {
                        fixed = fixed.substring(0, 11);
                    }
                    etInfo4.setText(fixed);
                    etInfo4.setSelection(fixed.length());
                    isUpdatingContact = false;
                }
            }
        });
    }

    private void setupPasswordWatchers() {
        etInfo6.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvInfo6Error.setVisibility(View.GONE);
                updatePasswordStrengthUI(s.toString());

                String confirm = etInfo7.getText().toString();
                if (!confirm.isEmpty() && s.toString().equals(confirm)) {
                    tvInfo7Error.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        etInfo7.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String password = etInfo6.getText().toString();
                if (s.length() == 0 || s.toString().equals(password)) {
                    tvInfo7Error.setVisibility(View.GONE);
                } else {
                    tvInfo7Error.setText("Passwords do not match");
                    tvInfo7Error.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private int calculatePasswordStrength(String password) {
        if (password.length() < 6) {
            return 1;
        }
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*") && password.matches(".*[a-z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[^a-zA-Z0-9].*")) score++;
        return Math.max(score, 1);
    }

    private void updateRuleState(TextView ruleView, boolean passed, String ruleText) {
        int metColor = Color.parseColor("#2E7D32");
        int defaultColor = Color.parseColor("#4A4A4A");
        ruleView.setText((passed ? "✓ " : "• ") + ruleText);
        ruleView.setTextColor(passed ? metColor : defaultColor);
    }

    private void updatePasswordStrengthUI(String password) {
        boolean hasMinLength = password.length() >= 8;
        boolean hasMixedCase = password.matches(".*[A-Z].*") && password.matches(".*[a-z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[^a-zA-Z0-9].*");

        updateRuleState(tvRuleLength, hasMinLength, "At least 8 characters");
        updateRuleState(tvRuleCase, hasMixedCase, "Uppercase and lowercase letters (A-Z, a-z)");
        updateRuleState(tvRuleNumber, hasNumber, "At least one number (0-9)");
        updateRuleState(tvRuleSpecial, hasSpecial, "At least one special character (!@#$...)");

        if (password.isEmpty()) {
            layoutPasswordStrength.setVisibility(View.GONE);
            return;
        }

        layoutPasswordStrength.setVisibility(View.VISIBLE);
        int score = calculatePasswordStrength(password);
        pbPasswordStrength.setProgress(score);

        String label;
        int color;
        switch (score) {
            case 4:
                label = "Strong";
                color = Color.parseColor("#2E7D32");
                break;
            case 3:
                label = "Good";
                color = Color.parseColor("#1565C0");
                break;
            case 2:
                label = "Fair";
                color = Color.parseColor("#EF6C00");
                break;
            default:
                label = "Weak";
                color = Color.parseColor("#C62828");
                break;
        }

        pbPasswordStrength.setProgressTintList(ColorStateList.valueOf(color));
        tvPasswordStrength.setText("Password strength: " + label);
        tvPasswordStrength.setTextColor(color);
    }

    private void registerUser() {
        clearErrors();

        String firstName = etInfo1.getText().toString().trim();
        String lastName = etInfo2.getText().toString().trim();
        String userName = etInfo3.getText().toString().trim();
        String contactNumber = etInfo4.getText().toString().trim();
        String email = etInfo5.getText().toString().trim();
        String password = etInfo6.getText().toString();
        String confirmPassword = etInfo7.getText().toString();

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
        } else if (userName.contains("@") || userName.contains(" ") || userName.contains("/")) {
            tvInfo3Error.setText("Username cannot contain '@', '/', or spaces");
            tvInfo3Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (userName.length() > 25) {
            tvInfo3Error.setText("Username must be at most 25 characters");
            tvInfo3Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(contactNumber) || contactNumber.equals("09")) {
            tvInfo4Error.setText("Please enter your contact number");
            tvInfo4Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (!contactNumber.matches("^09\\d{9}$")) {
            tvInfo4Error.setText("Enter a valid 11-digit PH mobile number (09XXXXXXXXX)");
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
        } else if (calculatePasswordStrength(password) < 2) {
            tvInfo6Error.setText("Password is too weak. Meet at least 2 of the rules above.");
            tvInfo6Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tvInfo7Error.setText("Please confirm your password");
            tvInfo7Error.setVisibility(View.VISIBLE);
            hasError = true;
        } else if (!password.equals(confirmPassword)) {
            tvInfo7Error.setText("Passwords do not match");
            tvInfo7Error.setVisibility(View.VISIBLE);
            hasError = true;
        }

        if (hasError) {
            return;
        }

        btnSignUp.setEnabled(false);
        String userNameLower = userName.toLowerCase(Locale.ROOT);

        // 1. Pre-check normalized username lock and any legacy accounts in Firestore
        db.collection("usernames").document(userNameLower)
                .get()
                .addOnSuccessListener(usernameDoc -> {
                    if (usernameDoc.exists()) {
                        btnSignUp.setEnabled(true);
                        tvInfo3Error.setText("Username is already taken");
                        tvInfo3Error.setVisibility(View.VISIBLE);
                        return;
                    }

                    db.collection("users")
                            .whereEqualTo("userName", userName)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(legacySnapshot -> {
                                if (!legacySnapshot.isEmpty()) {
                                    btnSignUp.setEnabled(true);
                                    tvInfo3Error.setText("Username is already taken");
                                    tvInfo3Error.setVisibility(View.VISIBLE);
                                    return;
                                }

                                createAccountAndClaimUsername(
                                        firstName,
                                        lastName,
                                        userName,
                                        userNameLower,
                                        contactNumber,
                                        email,
                                        password
                                );
                            })
                            .addOnFailureListener(e -> {
                                btnSignUp.setEnabled(true);
                                Toast.makeText(this, "Error checking username: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnSignUp.setEnabled(true);
                    Toast.makeText(this, "Error checking username: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void createAccountAndClaimUsername(
            String firstName,
            String lastName,
            String userName,
            String userNameLower,
            String contactNumber,
            String email,
            String password
    ) {
        // 2. Create Firebase Auth account
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        btnSignUp.setEnabled(true);
                        return;
                    }

                    String uid = firebaseUser.getUid();
                    DocumentReference usernameRef = db.collection("usernames").document(userNameLower);
                    DocumentReference userRef = db.collection("users").document(uid);

                    // 3. Atomically claim usernames/{userNameLower} and write users/{uid}
                    db.runTransaction(transaction -> {
                        DocumentSnapshot snapshot = transaction.get(usernameRef);
                        if (snapshot.exists()) {
                            throw new FirebaseFirestoreException(
                                    "Username is already taken",
                                    FirebaseFirestoreException.Code.ALREADY_EXISTS
                            );
                        }

                        Map<String, Object> usernameLock = new HashMap<>();
                        usernameLock.put("uid", uid);
                        usernameLock.put("userName", userName);

                        Map<String, Object> userData = new HashMap<>();
                        userData.put("firstName", firstName);
                        userData.put("lastName", lastName);
                        userData.put("userName", userName);
                        userData.put("userNameLower", userNameLower);
                        userData.put("contactNumber", contactNumber);
                        userData.put("email", email);
                        userData.put("profilePicture", "");

                        transaction.set(usernameRef, usernameLock);
                        transaction.set(userRef, userData);
                        return null;
                    }).addOnSuccessListener(unused -> {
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
                    }).addOnFailureListener(e -> {
                        // Roll back newly created Auth user so their email isn't left orphaned
                        firebaseUser.delete();
                        btnSignUp.setEnabled(true);

                        if (e instanceof FirebaseFirestoreException
                                && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ALREADY_EXISTS) {
                            tvInfo3Error.setText("Username is already taken");
                            tvInfo3Error.setVisibility(View.VISIBLE);
                        } else {
                            Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    btnSignUp.setEnabled(true);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearErrors() {
        tvInfo1Error.setVisibility(View.GONE);
        tvInfo2Error.setVisibility(View.GONE);
        tvInfo3Error.setVisibility(View.GONE);
        tvInfo4Error.setVisibility(View.GONE);
        tvInfo5Error.setVisibility(View.GONE);
        tvInfo6Error.setVisibility(View.GONE);
        tvInfo7Error.setVisibility(View.GONE);
    }
}