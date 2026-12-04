package com.itismob.s03.group5.cinemoto;

import android.widget.ImageButton;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class ForgotPasswordActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etResetEmail;
    private TextView tvResetEmailError;
    private Button btnSendReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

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

        etResetEmail = findViewById(R.id.etResetEmail);
        tvResetEmailError = findViewById(R.id.tvResetEmailError);
        btnSendReset = findViewById(R.id.btnSendReset);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        tvBackToLogin.setPaintFlags(tvBackToLogin.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvBackToLogin.setOnClickListener(v -> finish());
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        btnSendReset.setOnClickListener(v -> sendPasswordReset());
    }

    private void sendPasswordReset() {
        String email = etResetEmail.getText().toString().trim();

        if (email.isEmpty()) {
            setFieldError("Please enter your email address.");
            return;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setFieldError("Please enter a valid email address.");
            return;
        } else {
            clearFieldError();
        }

        btnSendReset.setEnabled(false);
        btnSendReset.setText("Sending...");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    btnSendReset.setEnabled(true);
                    btnSendReset.setText("Send Reset Link");

                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Password reset link sent! Check your inbox.",
                                Toast.LENGTH_LONG).show();
                        finish();
                    } else if (task.getException() instanceof FirebaseAuthInvalidUserException) {
                        setFieldError("No account found with this email address.");
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Failed to send reset email.";
                        Toast.makeText(ForgotPasswordActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setFieldError(String message) {
        etResetEmail.setBackgroundResource(R.drawable.edittext_border_error);
        tvResetEmailError.setText(message);
        tvResetEmailError.setVisibility(View.VISIBLE);
    }

    private void clearFieldError() {
        etResetEmail.setBackgroundResource(R.drawable.edittext_border);
        tvResetEmailError.setVisibility(View.GONE);
    }
}