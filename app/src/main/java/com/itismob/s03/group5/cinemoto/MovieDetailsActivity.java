package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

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

        // 1. Link UI Views matching XML layout IDs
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

        // Back button navigation
        btnBack.setOnClickListener(v -> finish());

        // 2. Receive the Movie object passed from MovieListActivity
        Movie movie = (Movie) getIntent().getSerializableExtra("MOVIE_DATA");

        // 3. Populate dynamic text and poster image from Movie object
        if (movie != null) {
            tvTitle.setText(movie.getTitle());
            tvContentRating.setText(movie.getContentRating());
            tvGenre.setText(movie.getGenre());
            tvRuntime.setText(movie.getRuntime());
            tvSynopsis.setText(movie.getSynopsis());
            tvDirector.setText("Director: " + movie.getDirector());
            tvCast.setText("Cast: " + movie.getCast());
            imgPoster.setImageResource(movie.getImageId());
        } else {
            Toast.makeText(this, "Movie data not found.", Toast.LENGTH_SHORT).show();
        }

        //Redirection on click to FilterActivity
        btnViewShowtimes.setOnClickListener(v -> {
            Intent intent = new Intent(MovieDetailsActivity.this, FilterActivity.class);
            startActivity(intent);
        });
    }

    //Check cinema status in onResume so showtimes update automatically when returning from FilterActivity
    @Override
    protected void onResume() {
        super.onResume();
        checkCinemaSelectionAndRender();
    }

    //Checks SharedPreferences to see if cinemas were selected,
    private void checkCinemaSelectionAndRender() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        boolean isCinemaSelected = prefs.getBoolean("is_cinema_selected", false);

        if (isCinemaSelected) {
            displayShowtimesData();
        } else {
            tvShowtimesEmpty.setVisibility(View.VISIBLE);
            llDates.setVisibility(View.GONE);
            llShowtimes.setVisibility(View.GONE);
        }
    }

    //Inflates date chips and cinema showtime slots from DataGenerator.
    private void displayShowtimesData() {
        tvShowtimesEmpty.setVisibility(View.GONE);
        llDates.setVisibility(View.VISIBLE);
        llShowtimes.setVisibility(View.VISIBLE);

        llDates.removeAllViews();
        llShowtimes.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);

        //Populate Date Chips
        String[][] dates = {
                {"TODAY", "", ""},
                {"THU", "22", "OCT"},
                {"FRI", "23", "OCT"},
                {"SAT", "24", "OCT"},
                {"SUN", "25", "OCT"}
        };

        for (int i = 0; i < dates.length; i++) {
            View dateChip = inflater.inflate(R.layout.item_date_chip, llDates, false);
            TextView tvDayName = dateChip.findViewById(R.id.tvDayName);
            TextView tvDayNumber = dateChip.findViewById(R.id.tvDayNumber);
            TextView tvMonth = dateChip.findViewById(R.id.tvMonth);

            tvDayName.setText(dates[i][0]);
            tvDayNumber.setText(dates[i][1]);
            tvMonth.setText(dates[i][2]);

            llDates.addView(dateChip);
        }

        //Fetch Cinema and Showtime Data directly from DataGenerator
        ArrayList<Cinema> cinemaList = DataGenerator.generateCinemaData();

        for (Cinema cinema : cinemaList) {
            View cinemaView = inflater.inflate(R.layout.item_cinema_showtime, llShowtimes, false);
            TextView tvCinemaName = cinemaView.findViewById(R.id.tvCinemaName);
            TextView tvExperience = cinemaView.findViewById(R.id.tvExperience);
            LinearLayout llSlots = cinemaView.findViewById(R.id.llSlots);

            tvCinemaName.setText(cinema.getName());
            if (cinema.getExperience() != null && !cinema.getExperience().isEmpty()) {
                tvExperience.setText(cinema.getExperience());
            } else {
                tvExperience.setVisibility(View.GONE);
            }

            String[] times = cinema.getShowtimes();

            if (times != null) {
                for (String time : times) {
                    View slotView = inflater.inflate(R.layout.item_showtime_slot, llSlots, false);
                    TextView tvTime = slotView.findViewById(R.id.tvTime);
                    ImageView ivPopcorn = slotView.findViewById(R.id.ivPopcorn);

                    tvTime.setText(time);

                    //Popcorn Icon click to toggle SharedPreferences notification state
                    ivPopcorn.setOnClickListener(v -> {
                        isNotified = !isNotified;
                        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                        prefs.edit().putBoolean("movie_notification", isNotified).apply();

                        if (isNotified) {
                            ivPopcorn.setImageResource(R.drawable.ic_popcorn_selected);
                            Toast.makeText(this, "Reminder set for " + time, Toast.LENGTH_SHORT).show();
                        } else {
                            ivPopcorn.setImageResource(R.drawable.ic_popcorn_unselected);
                            Toast.makeText(this, "Reminder removed.", Toast.LENGTH_SHORT).show();
                        }
                    });

                    llSlots.addView(slotView);
                }
            }
            llShowtimes.addView(cinemaView);
        }
    }
}