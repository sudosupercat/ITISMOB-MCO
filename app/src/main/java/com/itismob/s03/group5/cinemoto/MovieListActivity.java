package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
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

import java.util.ArrayList;
import java.util.Calendar;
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

    // Persisted Movie Filter States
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

    private String startDateText = null;
    private String endDateText = null;
    private String startTimeText = null;
    private String endTimeText = null;

    // Date Range state tracking
    private final Calendar startDateCal = Calendar.getInstance();
    private final Calendar endDateCal = Calendar.getInstance();
    private boolean hasStartDate = false;
    private boolean hasEndDate = false;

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

        this.movie = DataGenerator.generateMovieData();

        this.rvMovieList.setLayoutManager(new GridLayoutManager(this, 2));

        this.adapter = new MovieAdapter(this.movie);

        this.rvMovieList.setAdapter(adapter);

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

        //Clicking the Filter image opens the Filter Dialog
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

        // Buttons
        Button btnStartDate = dialogView.findViewById(R.id.btnStartDate);
        Button btnEndDate = dialogView.findViewById(R.id.btnEndDate);
        Button btnStartTime = dialogView.findViewById(R.id.btnStartTime);
        Button btnEndTime = dialogView.findViewById(R.id.btnEndTime);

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

        if (btnStartDate != null && startDateText != null) btnStartDate.setText(startDateText);
        if (btnEndDate != null && endDateText != null) btnEndDate.setText(endDateText);
        if (btnStartTime != null && startTimeText != null) btnStartTime.setText(startTimeText);
        if (btnEndTime != null && endTimeText != null) btnEndTime.setText(endTimeText);

        // Distance Spinner (optional)
        View spCinemasWithinView = dialogView.findViewById(R.id.spCinemasWithin);
        if (spCinemasWithinView instanceof Spinner) {
            Spinner spCinemasWithin = (Spinner) spCinemasWithinView;
            String[] distanceOptions = {"5km", "10km", "15km", "20km"};
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, distanceOptions);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCinemasWithin.setAdapter(spinnerAdapter);
        }

        // Date Pickers
        if (btnStartDate != null) {
            btnStartDate.setOnClickListener(v -> showStartDatePicker(btnStartDate, btnEndDate));
        }
        if (btnEndDate != null) {
            btnEndDate.setOnClickListener(v -> showEndDatePicker(btnEndDate));
        }

        // Time Pickers (12-hour format)
        if (btnStartTime != null) {
            btnStartTime.setOnClickListener(v -> showTimePicker(btnStartTime));
        }
        if (btnEndTime != null) {
            btnEndTime.setOnClickListener(v -> showTimePicker(btnEndTime));
        }

        // Action Buttons
        Button btnCancelFilter = dialogView.findViewById(R.id.btnCancelFilter);
        Button btnApplyFilter = dialogView.findViewById(R.id.btnApplyFilter);

        if (btnCancelFilter != null) {
            btnCancelFilter.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnApplyFilter != null) {
            btnApplyFilter.setOnClickListener(v -> {
                if (hasStartDate && hasEndDate && endDateCal.before(startDateCal)) {
                    Toast.makeText(this, "End date cannot be earlier than start date!", Toast.LENGTH_SHORT).show();
                    return;
                }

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

                if (btnStartDate != null && hasStartDate) startDateText = btnStartDate.getText().toString();
                if (btnEndDate != null && hasEndDate) endDateText = btnEndDate.getText().toString();
                if (btnStartTime != null) startTimeText = btnStartTime.getText().toString();
                if (btnEndTime != null) endTimeText = btnEndTime.getText().toString();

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
                    if (m.getGenre() != null && m.getGenre().equalsIgnoreCase(genre)) {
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

    private void showStartDatePicker(Button btnStartDate, Button btnEndDate) {
        Calendar cal = hasStartDate ? startDateCal : Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    startDateCal.set(year, month, dayOfMonth, 0, 0, 0);
                    startDateCal.set(Calendar.MILLISECOND, 0);
                    hasStartDate = true;

                    String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year);
                    btnStartDate.setText(selectedDate);

                    // If existing end date is before the new start date, reset end date
                    if (hasEndDate && endDateCal.before(startDateCal)) {
                        hasEndDate = false;
                        btnEndDate.setText("End Date");
                        endDateText = null;
                        Toast.makeText(this, "End date reset because it was earlier than start date", Toast.LENGTH_SHORT).show();
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showEndDatePicker(Button btnEndDate) {
        Calendar cal = hasEndDate ? endDateCal : (hasStartDate ? (Calendar) startDateCal.clone() : Calendar.getInstance());
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCal = Calendar.getInstance();
                    selectedCal.set(year, month, dayOfMonth, 0, 0, 0);
                    selectedCal.set(Calendar.MILLISECOND, 0);

                    if (hasStartDate && selectedCal.before(startDateCal)) {
                        Toast.makeText(this, "End date cannot be earlier than start date!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    endDateCal.set(year, month, dayOfMonth, 0, 0, 0);
                    endDateCal.set(Calendar.MILLISECOND, 0);
                    hasEndDate = true;

                    String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year);
                    btnEndDate.setText(selectedDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        // Restrict minimum date in UI to start date if selected
        if (hasStartDate) {
            datePickerDialog.getDatePicker().setMinDate(startDateCal.getTimeInMillis());
        }

        datePickerDialog.show();
    }

    private void showTimePicker(Button targetButton) {
        Calendar cal = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    // Converts 24-hour hourOfDay to 12-hour AM/PM format
                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) {
                        hour12 = 12;
                    }
                    String amPm = (hourOfDay >= 12) ? "PM" : "AM";
                    String formattedTime = String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm);
                    targetButton.setText(formattedTime);
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false // 12-hour view
        );
        timePickerDialog.show();
    }
}