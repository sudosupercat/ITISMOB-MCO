package com.itismob.s03.group5.cinemoto;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class FeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        TextView btnBack = findViewById(R.id.btnBack);
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        Spinner spinnerSelection = findViewById(R.id.spinnerSelection);
        TextView tvSelectionError = findViewById(R.id.tvSelectionError);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        TextView tvRatingError = findViewById(R.id.tvRatingError);
        EditText etReview = findViewById(R.id.etReview);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        boolean isCinemaReview = getIntent().getBooleanExtra("isCinemaReview", false);

        ArrayList<String> spinnerItems = new ArrayList<>();
        spinnerItems.add(isCinemaReview ? "Select a Cinema..." : "Select a Movie...");

        if (isCinemaReview) {
            tvHeaderTitle.setText("Cinema Review");
            tvSelectionError.setText("Please select a cinema name.");
            spinnerItems.add("SM Manila - Cinema 2");
            spinnerItems.add("Robinsons Place Manila - Cinema 1");
            spinnerItems.add("Ayala Malls Manila Bay - Cinema 5");
        } else {
            tvHeaderTitle.setText("Movie Review");
            tvSelectionError.setText("Please select a movie title.");
            spinnerItems.add("2 Valid Ids");
            spinnerItems.add("Buddy");
            spinnerItems.add("Godzilla Minus Zero");
            spinnerItems.add("Pee Mak");
            spinnerItems.add("Paradise Lost");
            spinnerItems.add("Red Crown");
            spinnerItems.add("Resident Evil");
            spinnerItems.add("Street Fighter");
            spinnerItems.add("Vampire Carnival");
            spinnerItems.add("Whalefall");
            spinnerItems.add("Wicker");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelection.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        btnSubmit.setOnClickListener(v -> {
            boolean hasError = false;

            if (spinnerSelection.getSelectedItemPosition() == 0) {
                spinnerSelection.setBackgroundResource(R.drawable.bg_selection_error);
                tvSelectionError.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                spinnerSelection.setBackgroundResource(R.drawable.edittext_border);
                tvSelectionError.setVisibility(View.GONE);
            }

            if (ratingBar.getRating() == 0) {
                tvRatingError.setVisibility(View.VISIBLE);
                hasError = true;
            } else {
                tvRatingError.setVisibility(View.GONE);
            }

            if (hasError) return;

            Toast.makeText(this, "Review submitted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
