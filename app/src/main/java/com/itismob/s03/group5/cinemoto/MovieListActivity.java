package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class MovieListActivity extends AppCompatActivity {

    private RecyclerView rvMovieList;
    private ArrayList<Movie> movie;
    private MovieAdapter adapter;
    private SearchView searchView;
    private CircleImageView profile_image;
    private ImageButton ivFilters;

    // Search query state
    private String currentSearchText = "";

    // Store movie filter states
    private boolean isHorrorChecked = false;
    private boolean isComedyChecked = false;
    private boolean isDramaChecked = false;
    private boolean isSciFiChecked = false;
    private boolean isActionChecked = false;

    private boolean isRatingGChecked = false;
    private boolean isRatingPGChecked = false;
    private boolean isRatingR13Checked = false;
    private boolean isRatingR16Checked = false;
    private boolean isRatingR18Checked = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Ensures status bar text/icons are always light (white)
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        setContentView(R.layout.activity_movie_list);

        searchView = findViewById(R.id.search_bar);
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint("Search by title");
        searchView.clearFocus();
        View header = findViewById(R.id.header);
        rvMovieList = findViewById(R.id.rvMovieList);

        // System bar insets handling to keep list bottom above navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            if (rvMovieList != null) {
                rvMovieList.setPadding(
                        rvMovieList.getPaddingLeft(),
                        rvMovieList.getPaddingTop(),
                        rvMovieList.getPaddingRight(),
                        bars.bottom
                );
            }
            return insets;
        });

//        this.movie = DataGenerator.generateMovieData();

        this.movie = new ArrayList<>();

        this.rvMovieList.setLayoutManager(new GridLayoutManager(this, 2));

        this.adapter = new MovieAdapter(this.movie);

        this.rvMovieList.setAdapter(adapter);

        loadMovies();

        //Clicking the profile image will lead to the Profile Activity
        profile_image = findViewById(R.id.profile_image);

        profile_image.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        //Search Bar Logic
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                currentSearchText = newText;
                applyMovieFilters();
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
        });

        //Open filter dialog if filter button is clicked
        ivFilters = findViewById(R.id.ivMovieFilters);

        if (ivFilters != null) {
            ivFilters.setOnClickListener(v -> showFilterDialog());
        }
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_movie_filter, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Checkboxes
        CheckBox cbHorror = dialogView.findViewById(R.id.cbHorror);
        CheckBox cbComedy = dialogView.findViewById(R.id.cbComedy);
        CheckBox cbDrama = dialogView.findViewById(R.id.cbDrama);
        CheckBox cbSciFi = dialogView.findViewById(R.id.cbSciFi);
        CheckBox cbAction = dialogView.findViewById(R.id.cbAction);

        CheckBox cbRatingG = dialogView.findViewById(R.id.cbRatingG);
        CheckBox cbRatingPG = dialogView.findViewById(R.id.cbRatingPG);
        CheckBox cbRatingR13 = dialogView.findViewById(R.id.cbRatingR13);
        CheckBox cbRatingR16 = dialogView.findViewById(R.id.cbRatingR16);
        CheckBox cbRatingR18 = dialogView.findViewById(R.id.cbRatingR18);


        // Restore persisted states when dialog opens
        if (cbHorror != null) cbHorror.setChecked(isHorrorChecked);
        if (cbComedy != null) cbComedy.setChecked(isComedyChecked);
        if (cbDrama != null) cbDrama.setChecked(isDramaChecked);
        if (cbSciFi != null) cbSciFi.setChecked(isSciFiChecked);
        if (cbAction != null) cbAction.setChecked(isActionChecked);

        if (cbRatingG != null) cbRatingG.setChecked(isRatingGChecked);
        if (cbRatingPG != null) cbRatingPG.setChecked(isRatingPGChecked);
        if (cbRatingR13 != null) cbRatingR13.setChecked(isRatingR13Checked);
        if (cbRatingR16 != null) cbRatingR16.setChecked(isRatingR16Checked);
        if (cbRatingR18 != null) cbRatingR18.setChecked(isRatingR18Checked);

        // Distance Spinner (optional)
        View spCinemasWithinView = dialogView.findViewById(R.id.spCinemasWithin);
        if (spCinemasWithinView instanceof Spinner) {
            Spinner spCinemasWithin = (Spinner) spCinemasWithinView;
            String[] distanceOptions = {"5km", "10km", "15km", "20km"};
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, distanceOptions);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCinemasWithin.setAdapter(spinnerAdapter);
        }

        // Action Buttons
        Button btnCancelFilter = dialogView.findViewById(R.id.btnCancelFilter);
        Button btnApplyFilter = dialogView.findViewById(R.id.btnApplyFilter);

        if (btnCancelFilter != null) {
            btnCancelFilter.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnApplyFilter != null) {
            btnApplyFilter.setOnClickListener(v -> {

                // Persist current dialog choices
                if (cbHorror != null) isHorrorChecked = cbHorror.isChecked();
                if (cbComedy != null) isComedyChecked = cbComedy.isChecked();
                if (cbDrama != null) isDramaChecked = cbDrama.isChecked();
                if (cbSciFi != null) isSciFiChecked = cbSciFi.isChecked();
                if (cbAction != null) isActionChecked = cbAction.isChecked();

                if (cbRatingG != null) isRatingGChecked = cbRatingG.isChecked();
                if (cbRatingPG != null) isRatingPGChecked = cbRatingPG.isChecked();
                if (cbRatingR13 != null) isRatingR13Checked = cbRatingR13.isChecked();
                if (cbRatingR16 != null) isRatingR16Checked = cbRatingR16.isChecked();
                if (cbRatingR18 != null) isRatingR18Checked = cbRatingR18.isChecked();

                applyMovieFilters();
                Toast.makeText(this, "Filters applied!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void applyMovieFilters() {
        ArrayList<String> selectedGenres = new ArrayList<>();
        if (isHorrorChecked) selectedGenres.add("Horror");
        if (isComedyChecked) selectedGenres.add("Comedy");
        if (isDramaChecked) selectedGenres.add("Drama");
        if (isSciFiChecked) selectedGenres.add("Sci-Fi");
        if (isActionChecked) selectedGenres.add("Action");

        ArrayList<String> selectedRatings = new ArrayList<>();
        if (isRatingGChecked) selectedRatings.add("G");
        if (isRatingPGChecked) selectedRatings.add("PG");
        if (isRatingR13Checked) selectedRatings.add("R13");
        if (isRatingR16Checked) selectedRatings.add("R16");
        if (isRatingR18Checked) selectedRatings.add("R18");

        ArrayList<Movie> filteredList = new ArrayList<>();

        for (Movie m : this.movie) {
            // 1. Search text check
            if (currentSearchText != null && !currentSearchText.isEmpty()) {
                if (m.getTitle() == null || !m.getTitle().toLowerCase().contains(currentSearchText.toLowerCase())) {
                    continue;
                }
            }

            // 2. Genre check (if genres are selected)
            if (!selectedGenres.isEmpty()) {
                boolean genreMatch = false;
                for (String genre : selectedGenres) {
                    if (m.getGenre() != null && m.getGenre().toLowerCase().contains(genre.toLowerCase())) {
                        genreMatch = true;
                        break;
                    }
                }
                if (!genreMatch) {
                    continue;
                }
            }

            // 3. Content Rating check (if ratings are selected)
            if (!selectedRatings.isEmpty()) {
                boolean ratingMatch = false;
                for (String rating : selectedRatings) {
                    if (m.getContentRating() != null) {
                        String normalizedMovieRating = m.getContentRating().replace("-", "");
                        String normalizedSelectedRating = rating.replace("-", "");
                        if (normalizedMovieRating.equalsIgnoreCase(normalizedSelectedRating)) {
                            ratingMatch = true;
                            break;
                        }
                    }
                }
                if (!ratingMatch) {
                    continue;
                }
            }

            filteredList.add(m);
        }

        adapter.setFilteredList(filteredList);
    }
    private void loadMovies() {
        FirebaseFirestore.getInstance().collection("movies").get()
                .addOnSuccessListener(snapshot -> {
                    movie.clear();
                    for (DocumentSnapshot doc : snapshot) {
                        Movie m = new Movie();
                        m.setId(doc.getId());
                        m.setTitle(doc.getString("title"));
                        m.setContentRating(doc.getString("contentRating"));
                        m.setGenre(joinList(doc.get("genre")));
                        m.setRuntime(doc.getString("runtime"));
                        m.setSynopsis(doc.getString("synopsis"));
                        m.setDirector(joinList(doc.get("director")));
                        m.setCast(joinList(doc.get("cast")));
                        m.setPosterUrl(doc.getString("posterUrl"));
                        movie.add(m);
                    }
                    applyMovieFilters();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private String joinList(Object value) {
        if (value instanceof List) {
            return TextUtils.join(", ", (List<?>) value);
        }
        if (value instanceof String) {
            return (String) value;
        }
        return "";
    }
}