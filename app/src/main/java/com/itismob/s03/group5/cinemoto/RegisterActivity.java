package com.itismob.s03.group5.cinemoto;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etInfo1 = findViewById(R.id.etInfo1);
        EditText etInfo2 = findViewById(R.id.etInfo2);
        EditText etInfo3 = findViewById(R.id.etInfo3);
        EditText etInfo4 = findViewById(R.id.etInfo4);
        EditText etInfo5 = findViewById(R.id.etInfo5);

        TextView tvInfo1Error = findViewById(R.id.tvInfo1Error);
        TextView tvInfo2Error = findViewById(R.id.tvInfo2Error);
        TextView tvInfo3Error = findViewById(R.id.tvInfo3Error);
        TextView tvInfo4Error = findViewById(R.id.tvInfo4Error);
        TextView tvInfo5Error = findViewById(R.id.tvInfo5Error);

        Button btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> {
            boolean hasError = false;

            // 2a. Missing Information Check[cite: 10]
            if (etInfo1.getText().toString().trim().isEmpty()) {
                etInfo1.setBackgroundResource(R.drawable.edittext_border_error);
                tvInfo1Error.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etInfo1.setBackgroundResource(R.drawable.edittext_border);
                tvInfo1Error.setVisibility(View.GONE);
            }

            if (etInfo2.getText().toString().trim().isEmpty()) {
                etInfo2.setBackgroundResource(R.drawable.edittext_border_error);
                tvInfo2Error.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etInfo2.setBackgroundResource(R.drawable.edittext_border);
                tvInfo2Error.setVisibility(View.GONE);
            }

            if (etInfo3.getText().toString().trim().isEmpty()) {
                etInfo3.setBackgroundResource(R.drawable.edittext_border_error);
                tvInfo3Error.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etInfo3.setBackgroundResource(R.drawable.edittext_border);
                tvInfo3Error.setVisibility(View.GONE);
            }

            if (etInfo4.getText().toString().trim().isEmpty()) {
                etInfo4.setBackgroundResource(R.drawable.edittext_border_error);
                tvInfo4Error.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etInfo4.setBackgroundResource(R.drawable.edittext_border);
                tvInfo4Error.setVisibility(View.GONE);
            }

            if (etInfo5.getText().toString().trim().isEmpty()) {
                etInfo5.setBackgroundResource(R.drawable.edittext_border_error);
                tvInfo5Error.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                etInfo5.setBackgroundResource(R.drawable.edittext_border);
                tvInfo5Error.setVisibility(View.GONE);
            }

            if (!hasError) {
                // 2b. User enters necessary credentials, redirect to Login[cite: 10]
                finish();
            }
        });
    }
}