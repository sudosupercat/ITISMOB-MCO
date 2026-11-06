package com.itismob.s03.group5.cinemoto;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class FeedbackActivity extends AppCompatActivity {

    private boolean isItemSelected = false; // Tracks if a movie/cinema was selected

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        TextView btnBack = findViewById(R.id.btnBack);
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        TextView tvSelectionInput = findViewById(R.id.tvSelectionInput);
        TextView tvSelectionError = findViewById(R.id.tvSelectionError);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        TextView tvRatingError = findViewById(R.id.tvRatingError);
        EditText etReview = findViewById(R.id.etReview);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        // Optional: Check Intent to see if this is for a Movie or Cinema
        boolean isCinemaReview = getIntent().getBooleanExtra("isCinemaReview", false);
        if (isCinemaReview) {
            tvHeaderTitle.setText("Cinema Review");
            tvSelectionInput.setText("Cinema Name");
            tvSelectionError.setText("Please select a cinema name.");
        } else {
            tvHeaderTitle.setText("Movie Review");
            tvSelectionInput.setText("Movie Title");
            tvSelectionError.setText("Please select a movie title.");
        }

        // 4. Back button logic -> return to previous screen
        btnBack.setOnClickListener(v -> finish());

        // Dummy logic to simulate selecting a Movie/Cinema in the prototype
        tvSelectionInput.setOnClickListener(v -> {
            isItemSelected = true;
            tvSelectionInput.setText(isCinemaReview ? "SM Megamall" : "The Grand Budapest Hotel");
            tvSelectionInput.setBackgroundResource(0); // Clear error border
            tvSelectionError.setVisibility(View.GONE);
        });

        btnSubmit.setOnClickListener(v -> {
            boolean hasError = false;

            // 1. Check if movie title/cinema name is selected
            if (!isItemSelected) {
                tvSelectionInput.setBackgroundResource(R.drawable.bg_selection_error); // Input box becomes red
                tvSelectionError.setVisibility(View.VISIBLE); // Text appears below
                hasError = true;
            } else {
                tvSelectionInput.setBackgroundResource(0);
                tvSelectionError.setVisibility(View.GONE);
            }

            // 2. Check if star rating is selected
            if (ratingBar.getRating() == 0) {
                tvRatingError.setVisibility(View.VISIBLE); // Text appears below stars
                hasError = true;
            } else {
                tvRatingError.setVisibility(View.GONE);
            }

            if (hasError) return;

            // 3 & 4. Submit with stars (and optional review) -> Toast and return
            Toast.makeText(this, "Review submitted or smth idk", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
