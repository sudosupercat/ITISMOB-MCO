package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

public class MovieDetailsActivity extends AppCompatActivity {

    private ImageView imgPoster;
    private ImageButton btnBack;
    private TextView tvTitle, tvContentRating, tvGenre, tvRuntime;
    private TextView tvSynopsis, tvDirector, tvCast;
    private RecyclerView rvReviews;
    private TextView tvNoReviews, tvShowtimesEmpty;
    private LinearLayout llDates, llShowtimes;
    private Button btnViewShowtimes;

    private boolean isNotified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        // 1. find views of the IDs
        imgPoster = findViewById(R.id.imgPoster);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvContentRating = findViewById(R.id.tvContentRating);
        tvGenre = findViewById(R.id.tvGenre);
        tvRuntime = findViewById(R.id.tvRuntime);
        tvSynopsis = findViewById(R.id.tvSynopsis);
        tvDirector = findViewById(R.id.tvDirector);
        tvCast = findViewById(R.id.tvCast);
        rvReviews = findViewById(R.id.rvReviews);
        tvNoReviews = findViewById(R.id.tvNoReviews);
        llDates = findViewById(R.id.llDates);
        llShowtimes = findViewById(R.id.llShowtimes);
        tvShowtimesEmpty = findViewById(R.id.tvShowtimesEmpty);
        btnViewShowtimes = findViewById(R.id.btnViewShowtimes);

        // Back button functionality
        btnBack.setOnClickListener(v -> finish());

        // 2. Receive the Movie object passed from MovieListActivity
        Movie movie = (Movie) getIntent().getSerializableExtra("MOVIE_DATA");

        // 3. Populate dynamic text/images if available, with standalone fallbacks
        if (movie != null) {
            tvTitle.setText(movie.getTitle());
            tvContentRating.setText(movie.getContentRating());
            tvGenre.setText(movie.getGenre());
            tvRuntime.setText(movie.getRuntime());
            tvSynopsis.setText(movie.getSynopsis());
            tvDirector.setText("Director: " + movie.getDirector());
            tvCast.setText("Cast: " + movie.getCast());
            imgPoster.setImageResource(movie.getImageId());
        }
//        else {
//            // Fallback default values for independent testing straight from Manifest
//            tvTitle.setText("2 Valid IDs");
//            tvContentRating.setText("PG");
//            tvGenre.setText("Drama");
//            tvRuntime.setText("1h 33m");
//            tvSynopsis.setText("Test test test test test");
//            tvDirector.setText("Director: Test Test");
//            tvCast.setText("Cast: Test Test");
//        }

        // Setup SharedPreferences for reminder state (using popcorn or view button action if needed)
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        isNotified = prefs.getBoolean("movie_notification", false);

        // Setup click listeners
        btnViewShowtimes.setOnClickListener(v -> {
            Intent intent = new Intent(MovieDetailsActivity.this, FilterActivity.class);
            startActivity(intent);
        });
    }
}