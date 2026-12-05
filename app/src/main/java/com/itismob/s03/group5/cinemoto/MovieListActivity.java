package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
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

import com.google.firebase.firestore.CollectionReference;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MovieListActivity extends AppCompatActivity {

    private RecyclerView rvMovieList;
    private ArrayList<Movie> movie;
    private MovieAdapter adapter;
    private SearchView searchView;
    private ImageView profile_image;
    private ImageButton ivFilters;

    // Search query state
    private String currentSearchText = "";

    // Dynamic Genres from Firestore
    private final List<String> fetchedGenres = new ArrayList<>();
    private final Set<String> selectedGenresSet = new HashSet<>();

    // Content Rating filter states
    private boolean isRatingGChecked = false;
    private boolean isRatingPGChecked = false;
    private boolean isRatingR13Checked = false;
    private boolean isRatingR16Checked = false;
    private boolean isRatingR18Checked = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Ensures status bar background is white and text/icons are dark (black) in both light and dark modes
        getWindow().setStatusBarColor(Color.WHITE);
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(true);
        }

        setContentView(R.layout.activity_movie_list);

        searchView = findViewById(R.id.search_bar);
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint("Search by title");
        searchView.clearFocus();
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        if (searchEditText != null) {
            searchEditText.setHintTextColor(Color.parseColor("#111C14"));
            searchEditText.setTextColor(Color.parseColor("#111C14"));
        }
        View header = findViewById(R.id.header);
        rvMovieList = findViewById(R.id.rvMovieList);

        // System bar insets handling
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

        try {
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build();
            FirebaseFirestore.getInstance().setFirestoreSettings(settings);
        } catch (IllegalStateException e) {

        }

        this.movie = new ArrayList<>();
        this.rvMovieList.setLayoutManager(new GridLayoutManager(this, 2));
        this.adapter = new MovieAdapter(this.movie);
        this.rvMovieList.setAdapter(adapter);

        // Load Movies and Genres from Firestore
        loadGenres();
        loadMovies();

        // Profile click navigation
        profile_image = findViewById(R.id.profile_image);
        loadProfilePicture();
        profile_image.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        // Search Bar Logic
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

        // Filter button click logic
        ivFilters = findViewById(R.id.ivMovieFilters);
        if (ivFilters != null) {
            ivFilters.setOnClickListener(v -> showFilterDialog());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfilePicture();
        ReminderDialogs.maybeShowPopups(this);
    }

    private void loadProfilePicture() {
        if (profile_image != null) {
            SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
            int pfpIndex = prefs.getInt("profile_picture_index", 0);
            if (pfpIndex >= 1 && pfpIndex <= 10) {
                int resId = getResources().getIdentifier("pfp_" + pfpIndex, "drawable", getPackageName());
                if (resId != 0) {
                    profile_image.setImageResource(resId);
                }
            }
        }
    }

    private void loadGenres() {
        CollectionReference ref = FirebaseFirestore.getInstance().collection("genres");

        ref.get(Source.CACHE)
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        readGenres(snapshot);
                    } else {
                        ref.get(Source.SERVER)
                                .addOnSuccessListener(serverSnapshot -> {
                                    readGenres(serverSnapshot);
                                })
                                .addOnFailureListener(e -> populateDefaultGenres());
                    }
                })
                .addOnFailureListener(e -> populateDefaultGenres());
    }

    private void readGenres(QuerySnapshot snapshot) {
        fetchedGenres.clear();
        for (DocumentSnapshot doc : snapshot) {
            String genreName = doc.getString("name");
            if (genreName == null || genreName.trim().isEmpty()) {
                genreName = doc.getId();
            }
            if (!genreName.trim().isEmpty() && !fetchedGenres.contains(genreName.trim())) {
                fetchedGenres.add(genreName.trim());
            }
        }
        if (fetchedGenres.isEmpty()) populateDefaultGenres();
    }

    private void populateDefaultGenres() {
        if (fetchedGenres.isEmpty()) {
            fetchedGenres.add("Horror");
            fetchedGenres.add("Comedy");
            fetchedGenres.add("Drama");
            fetchedGenres.add("Sci-Fi");
            fetchedGenres.add("Action");
            fetchedGenres.add("Thriller");
        }
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_movie_filter, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // 1. Dynamic Genres Grid
        GridLayout glGenres = dialogView.findViewById(R.id.glGenres);
        if (glGenres != null) {
            glGenres.removeAllViews();
            for (String genreName : fetchedGenres) {
                MaterialCheckBox cb = new MaterialCheckBox(this);
                cb.setText(genreName); // Sets the genre name from the "name" field
                cb.setTextColor(Color.parseColor("#111C14"));
                cb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#217E38")));
                cb.setButtonIconTintList(ColorStateList.valueOf(Color.WHITE));

                if (selectedGenresSet.contains(genreName)) {
                    cb.setChecked(true);
                }

                glGenres.addView(cb);
            }
        }

        // 2. Content Rating Checkboxes
        CheckBox cbRatingG = dialogView.findViewById(R.id.cbRatingG);
        CheckBox cbRatingPG = dialogView.findViewById(R.id.cbRatingPG);
        CheckBox cbRatingR13 = dialogView.findViewById(R.id.cbRatingR13);
        CheckBox cbRatingR16 = dialogView.findViewById(R.id.cbRatingR16);
        CheckBox cbRatingR18 = dialogView.findViewById(R.id.cbRatingR18);

        if (cbRatingG != null) cbRatingG.setChecked(isRatingGChecked);
        if (cbRatingPG != null) cbRatingPG.setChecked(isRatingPGChecked);
        if (cbRatingR13 != null) cbRatingR13.setChecked(isRatingR13Checked);
        if (cbRatingR16 != null) cbRatingR16.setChecked(isRatingR16Checked);
        if (cbRatingR18 != null) cbRatingR18.setChecked(isRatingR18Checked);

        // Action Buttons
        Button btnCancelFilter = dialogView.findViewById(R.id.btnCancelFilter);
        Button btnApplyFilter = dialogView.findViewById(R.id.btnApplyFilter);

        if (btnCancelFilter != null) {
            btnCancelFilter.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnApplyFilter != null) {
            btnApplyFilter.setOnClickListener(v -> {
                  // Save checked dynamic genres
                selectedGenresSet.clear();
                if (glGenres != null) {
                    for (int i = 0; i < glGenres.getChildCount(); i++) {
                        View child = glGenres.getChildAt(i);
                        if (child instanceof CheckBox) {
                            CheckBox cb = (CheckBox) child;
                            if (cb.isChecked()) {
                                selectedGenresSet.add(cb.getText().toString());
                            }
                        }
                    }
                }

                // Save rating choices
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

            // 2. Genre check (using dynamic genres set)
            if (!selectedGenresSet.isEmpty()) {
                boolean genreMatch = false;
                for (String genre : selectedGenresSet) {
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
        CollectionReference ref = FirebaseFirestore.getInstance().collection("movies");
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);

        long lastFetch = prefs.getLong("movies_last_fetch", 0);
        boolean isStale = System.currentTimeMillis() - lastFetch > 24 * 60 * 60 * 1000;

        ref.get(Source.CACHE)
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) showMovies(snapshot);
                    if (snapshot.isEmpty() || isStale) fetchMoviesFromServer(ref, prefs);
                })
                .addOnFailureListener(e -> fetchMoviesFromServer(ref, prefs));
    }

    private void fetchMoviesFromServer(CollectionReference ref, SharedPreferences prefs) {
        ref.get(Source.SERVER).addOnSuccessListener(snapshot -> {
            prefs.edit().putLong("movies_last_fetch", System.currentTimeMillis()).apply();
            showMovies(snapshot);
        });
    }

    private void showMovies(QuerySnapshot snapshot) {
        movie.clear();
        for (DocumentSnapshot doc : snapshot) {
            Movie m = new Movie();
            m.setId(doc.getId());
            m.setTitle(doc.getString("title"));
            m.setContentRating(doc.getString("contentRating"));
            m.setGenre(joinList(doc.get("genre")));
            m.setRuntime(parseRuntime(doc.get("runtime")));
            m.setSynopsis(doc.getString("synopsis"));
            m.setDirector(joinList(doc.get("director")));
            m.setCast(joinList(doc.get("cast")));
            m.setPosterUrl(doc.getString("posterUrl"));
            movie.add(m);
        }
        applyMovieFilters();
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

    private String parseRuntime(Object value) {
        if (value instanceof Number) {
            return formatMinutes(((Number) value).longValue());
        }
        if (value instanceof String) {
            String str = ((String) value).trim();
            try {
                return formatMinutes(Long.parseLong(str));
            } catch (NumberFormatException e) {
                return str;
            }
        }
        if (value instanceof List) {
            return TextUtils.join(", ", (List<?>) value);
        }
        return "";
    }

    private String formatMinutes(long totalMinutes) {
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        if (hours > 0 && mins > 0) return hours + "h " + mins + "m";
        if (hours > 0) return hours + "h";
        return mins + "m";
    }
}
