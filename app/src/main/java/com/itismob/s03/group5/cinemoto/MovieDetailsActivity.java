package com.itismob.s03.group5.cinemoto;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.bumptech.glide.Glide;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeSet;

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
    private String selectedDateString = "";
    private Movie currentMovie;
    private static final int FINE_PERMISSION_CODE = 1;
    private Location currentLocation;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private TextView tvLocationStatus;
    private Button btnUseLocation;
    private ListenerRegistration reviewsListener;
    private final ArrayList<MovieReview> movieReviews = new ArrayList<>();
    private MovieReviewAdapter movieReviewAdapter;

    // Cinema Filter Date/Time Range State
    private final Calendar filterStartDateCal = Calendar.getInstance();
    private final Calendar filterEndDateCal = Calendar.getInstance();
    private boolean hasFilterStartDate = false;
    private boolean hasFilterEndDate = false;

    private int filterStartTimeMinutes = -1;
    private int filterEndTimeMinutes = -1;

    // Firestore Screenings and Cinema documents cache
    private final List<DocumentSnapshot> firestoreScreenings = new ArrayList<>();
    private final Map<String, DocumentSnapshot> cinemaDocsMap = new HashMap<>();
    private List<DocumentSnapshot> visibleScreenings = new ArrayList<>();
    private boolean screeningsLoaded = false;

    private static final long SCREENINGS_TTL_MS = 15 * 60 * 1000L;
    private static final long CINEMAS_TTL_MS = 24 * 60 * 60 * 1000L;
    private static final long REVIEWS_TTL_MS = 10 * 60 * 1000L;
    private static final int REVIEWS_LIMIT = 10;

    private static final TimeZone PH_TZ = TimeZone.getTimeZone("Asia/Manila");
    private static final boolean HIDE_PAST_SCREENINGS = true;
    private static final int MAX_CINEMAS_SHOWN = 0; // 0 = show every cinema
    private static final List<String> AYALA_IDS = Arrays.asList(
            "ayala_malls_feliz", "ayala_malls_manila_bay", "ayala_malls_nuvali",
            "ayala_malls_vermosa", "ayala_malls_vertis_north", "bonifacio_high_street",
            "fairview_terraces", "glorietta", "greenbelt", "harbor_point_mall",
            "market_market", "marquee_mall", "trinoma", "up_town_center");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        SharedPreferences savedPrefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        if (savedPrefs.getBoolean("use_location", false)) {
            currentLocation = new Location("saved");
            currentLocation.setLatitude(savedPrefs.getFloat("saved_lat", 0f));
            currentLocation.setLongitude(savedPrefs.getFloat("saved_lng", 0f));
        }

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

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

        // Connect View Showtimes button to cinema filter dialog
        if (btnViewShowtimes != null) {
            btnViewShowtimes.setOnClickListener(v -> showCinemaFilterDialog());
        }

        // 2. Receive the Movie object passed from MovieListActivity
        Movie movie = (Movie) getIntent().getSerializableExtra("MOVIE_DATA");
        currentMovie = movie;

        // 3. Populate dynamic text, poster image, and live Firestore reviews
        if (movie != null) {
            tvTitle.setText(movie.getTitle());
            tvContentRating.setText(movie.getContentRating());
            tvGenre.setText(movie.getGenre());
            tvRuntime.setText(movie.getRuntime());
            tvSynopsis.setText(movie.getSynopsis());
            tvDirector.setText(movie.getDirector());
            tvCast.setText(movie.getCast());
            String posterUrl = movie.getPosterUrl();
            if (posterUrl != null && !posterUrl.isEmpty()) {
                Glide.with(this)
                        .load(posterUrl)
                        .into(imgPoster);
            } else if (movie.getImageId() != 0) {
                imgPoster.setImageResource(movie.getImageId());
            } else {
                imgPoster.setImageResource(R.drawable.poster_no_poster);
            }

            rvReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            movieReviewAdapter = new MovieReviewAdapter(movieReviews);
            rvReviews.setAdapter(movieReviewAdapter);

            loadReviews(movie);
            loadScreeningsAndCinemasFromFirestore(movie);
        } else {
            Toast.makeText(this, "Movie data not found.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadScreeningsAndCinemasFromFirestore(Movie movie) {
        if (movie == null) return;
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("is_cinema_selected", false)) return;
        loadCinemas();
        loadScreenings(movie);
    }

    private void loadScreenings(Movie movie) {
        if (movie == null) return;

        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        Query query = FirebaseFirestore.getInstance()
                .collection("screenings")
                .whereEqualTo("movie", movie.getId());

        String key = "screenings_fetched_at_" + movie.getId();
        boolean fresh = System.currentTimeMillis() - prefs.getLong(key, 0L) < SCREENINGS_TTL_MS;

        if (fresh) {
            query.get(Source.CACHE)
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.isEmpty()) fetchScreeningsFromServer(query, prefs, key);
                        else showScreenings(snapshot);
                    })
                    .addOnFailureListener(e -> fetchScreeningsFromServer(query, prefs, key));
        } else {
            fetchScreeningsFromServer(query, prefs, key);
        }
    }

    private void fetchScreeningsFromServer(Query query, SharedPreferences prefs, String key) {
        query.get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    prefs.edit().putLong(key, System.currentTimeMillis()).apply();
                    showScreenings(snapshot);
                })
                .addOnFailureListener(e -> {
                    Log.e("Screenings", "Server load failed, trying cache", e);
                    query.get(Source.CACHE)
                            .addOnSuccessListener(this::showScreenings)
                            .addOnFailureListener(e2 -> {
                                Log.e("Screenings", "Cache load failed", e2);
                                screeningsLoaded = true;
                                checkCinemaSelectionAndRender();
                            });
                });
    }

    private void showScreenings(QuerySnapshot snapshot) {
        firestoreScreenings.clear();
        for (DocumentSnapshot doc : snapshot) {
            firestoreScreenings.add(doc);
        }
        screeningsLoaded = true;
        checkCinemaSelectionAndRender();
        TreeSet<String> cinemaIds = new TreeSet<>();
        for (DocumentSnapshot doc : firestoreScreenings) cinemaIds.add(getCinemaId(doc));
        Log.d("ScreeningsDebug", "movieId=" + (currentMovie != null ? currentMovie.getId() : "null")
                + ", count=" + snapshot.size() + ", cinemas=" + cinemaIds);
    }

    private void loadCinemas() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        CollectionReference ref = FirebaseFirestore.getInstance().collection("cinemas");

        String key = "cinemas_fetched_at";
        boolean fresh = System.currentTimeMillis() - prefs.getLong(key, 0L) < CINEMAS_TTL_MS;

        if (fresh) {
            ref.get(Source.CACHE)
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.isEmpty()) fetchCinemasFromServer(ref, prefs, key);
                        else showCinemas(snapshot);
                    })
                    .addOnFailureListener(e -> fetchCinemasFromServer(ref, prefs, key));
        } else {
            fetchCinemasFromServer(ref, prefs, key);
        }
    }

    private void fetchCinemasFromServer(CollectionReference ref, SharedPreferences prefs, String key) {
        ref.get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    prefs.edit().putLong(key, System.currentTimeMillis()).apply();
                    showCinemas(snapshot);
                })
                .addOnFailureListener(e -> {
                    Log.e("Cinemas", "Server load failed, trying cache", e);
                    ref.get(Source.CACHE)
                            .addOnSuccessListener(this::showCinemas)
                            .addOnFailureListener(e2 -> Log.e("Cinemas", "Cache load failed", e2));
                });
    }

    private void showCinemas(QuerySnapshot snapshot) {
        cinemaDocsMap.clear();
        for (DocumentSnapshot cDoc : snapshot) {
            cinemaDocsMap.put(cDoc.getId(), cDoc);
        }
        checkCinemaSelectionAndRender();
    }

    private void loadReviews(Movie movie) {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        Query query = FirebaseFirestore.getInstance().collection("movie_reviews")
                .whereEqualTo("movieId", movie.getId());

        String key = "reviews_fetch_" + movie.getId();
        boolean isStale = System.currentTimeMillis() - prefs.getLong(key, 0) > REVIEWS_TTL_MS;

        query.get(Source.CACHE)
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty() || !isStale) showReviews(movie, snapshot);
                    if (isStale) fetchReviewsFromServer(movie, query, prefs, key);
                })
                .addOnFailureListener(e -> fetchReviewsFromServer(movie, query, prefs, key));
    }

    private void fetchReviewsFromServer(Movie movie, Query query, SharedPreferences prefs, String key) {
        query.get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    prefs.edit().putLong(key, System.currentTimeMillis()).apply();
                    showReviews(movie, snapshot);
                })
                .addOnFailureListener(e -> Log.e("Reviews", "Server load failed", e));
    }

    private void showReviews(Movie movie, QuerySnapshot snapshots) {
        List<DocumentSnapshot> docs = new ArrayList<>(snapshots.getDocuments());
        Collections.sort(docs, (a, b) -> {
            Timestamp t1 = a.getTimestamp("createdAt");
            Timestamp t2 = b.getTimestamp("createdAt");
            long m1 = t1 != null ? t1.toDate().getTime() : 0L;
            long m2 = t2 != null ? t2.toDate().getTime() : 0L;
            return Long.compare(m2, m1);
        });
        if (docs.size() > REVIEWS_LIMIT) docs = new ArrayList<>(docs.subList(0, REVIEWS_LIMIT));

        movieReviews.clear();
        SimpleDateFormat sdf = new SimpleDateFormat("'Reviewed on' dd MMM yyyy", Locale.ENGLISH);

        for (DocumentSnapshot doc : docs) {
            String comment = doc.getString("comment");
            Long ratingLong = doc.getLong("rating");
            int stars = ratingLong != null ? ratingLong.intValue() : 5;
            Timestamp ts = doc.getTimestamp("createdAt");
            String dateStr = ts != null ? sdf.format(ts.toDate()) : "Reviewed recently";

            MovieReview review = new MovieReview(movie, comment != null ? comment : "", stars, dateStr);
            review.setPhotoBase64(doc.getString("photoBase64"));
            review.setUserName(doc.getString("userName"));
            movieReviews.add(review);
        }

        if (movieReviewAdapter != null) {
            movieReviewAdapter.notifyDataSetChanged();
        }

        if (movieReviews.isEmpty()) {
            tvNoReviews.setVisibility(View.VISIBLE);
            rvReviews.setVisibility(View.GONE);
        } else {
            tvNoReviews.setVisibility(View.GONE);
            rvReviews.setVisibility(View.VISIBLE);
        }
    }

    private void showCinemaFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_cinema_filter, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Checkboxes - Experience
        MaterialCheckBox cbImax = dialogView.findViewById(R.id.cbImax);
        MaterialCheckBox cbAGiant = dialogView.findViewById(R.id.cbAGiant);
        MaterialCheckBox cb4dx = dialogView.findViewById(R.id.cb4dx);
        MaterialCheckBox cbScreenX = dialogView.findViewById(R.id.cbScreenX);
        MaterialCheckBox cbRegular = dialogView.findViewById(R.id.cbRegular);
        MaterialCheckBox cb3d = dialogView.findViewById(R.id.cb3d);

        // Checkboxes - Company
        MaterialCheckBox cbSM = dialogView.findViewById(R.id.cbSM);
        MaterialCheckBox cbAyala = dialogView.findViewById(R.id.cbAyala);
        MaterialCheckBox cbRobinsons = dialogView.findViewById(R.id.cbRobinsons);

        // Spinner - Cinemas within
        Spinner spCinemasWithin = dialogView.findViewById(R.id.spCinemasWithin);
        if (spCinemasWithin != null) {
            String[] distanceOptions = {"5km", "10km", "15km", "20km"};
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, distanceOptions) {
                @NonNull
                @Override
                public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    view.setBackgroundColor(Color.WHITE);
                    TextView tv = view.findViewById(android.R.id.text1);
                    if (tv != null) tv.setTextColor(Color.parseColor("#000000"));
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    view.setBackgroundColor(Color.WHITE);
                    TextView tv = view.findViewById(android.R.id.text1);
                    if (tv != null) tv.setTextColor(Color.parseColor("#000000"));
                    return view;
                }
            };
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCinemasWithin.setAdapter(spinnerAdapter);
        }

        // Location button
        btnUseLocation = dialogView.findViewById(R.id.btnUseLocation);
        tvLocationStatus = dialogView.findViewById(R.id.tvLocationStatus);

        if (currentLocation != null) {
            tvLocationStatus.setText("Using location");
            btnUseLocation.setText("Stop using location");
        }

        btnUseLocation.setOnClickListener(v -> {
            if (currentLocation != null) {
                currentLocation = null;
                tvLocationStatus.setText("Location not set");
                btnUseLocation.setText("Use my location");
            } else {
                getLastLocation();
            }
        });

        // Date and Time buttons
        Button btnStartDate = dialogView.findViewById(R.id.btnStartDate);
        Button btnEndDate = dialogView.findViewById(R.id.btnEndDate);
        Button btnStartTime = dialogView.findViewById(R.id.btnStartTime);
        Button btnEndTime = dialogView.findViewById(R.id.btnEndTime);

        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        boolean filterImax = prefs.getBoolean("filter_imax", false);
        boolean filterAGiant = prefs.getBoolean("filter_agiant", false);
        boolean filter4dx = prefs.getBoolean("filter_4dx", false);
        boolean filterScreenX = prefs.getBoolean("filter_screenx", false);
        boolean filterRegular = prefs.getBoolean("filter_regular", false);
        boolean filter3d = prefs.getBoolean("filter_3d", false);

        boolean filterSM = prefs.getBoolean("filter_sm", false);
        boolean filterAyala = prefs.getBoolean("filter_ayala", false);
        boolean filterRobinsons = prefs.getBoolean("filter_robinsons", false);

        if (cbImax != null) cbImax.setChecked(filterImax);
        if (cbAGiant != null) cbAGiant.setChecked(filterAGiant);
        if (cb4dx != null) cb4dx.setChecked(filter4dx);
        if (cbScreenX != null) cbScreenX.setChecked(filterScreenX);
        if (cbRegular != null) cbRegular.setChecked(filterRegular);
        if (cb3d != null) cb3d.setChecked(filter3d);

        if (cbSM != null) cbSM.setChecked(filterSM);
        if (cbAyala != null) cbAyala.setChecked(filterAyala);
        if (cbRobinsons != null) cbRobinsons.setChecked(filterRobinsons);

        String savedStartDate = prefs.getString("filter_start_date", "Start Date");
        String savedEndDate = prefs.getString("filter_end_date", "End Date");
        String savedStartTime = prefs.getString("filter_start_time", "Start Time");
        String savedEndTime = prefs.getString("filter_end_time", "End Time");

        if (btnStartDate != null && !savedStartDate.equals("Start Date")) {
            btnStartDate.setText(savedStartDate);
        }
        if (btnEndDate != null && !savedEndDate.equals("End Date")) {
            btnEndDate.setText(savedEndDate);
        }
        if (btnStartTime != null && !savedStartTime.equals("Start Time")) {
            btnStartTime.setText(savedStartTime);
        }
        if (btnEndTime != null && !savedEndTime.equals("End Time")) {
            btnEndTime.setText(savedEndTime);
        }

        if (btnStartDate != null) {
            btnStartDate.setOnClickListener(v -> {
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                Calendar maxCal = Calendar.getInstance();
                maxCal.add(Calendar.MONTH, 3);

                Calendar cal = hasFilterStartDate ? filterStartDateCal : Calendar.getInstance();
                DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                    filterStartDateCal.set(year, month, dayOfMonth, 0, 0, 0);
                    filterStartDateCal.set(Calendar.MILLISECOND, 0);
                    hasFilterStartDate = true;

                    String dateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", month + 1, dayOfMonth, year);
                    btnStartDate.setText(dateStr);

                    if (hasFilterEndDate && filterEndDateCal.before(filterStartDateCal)) {
                        hasFilterEndDate = false;
                        if (btnEndDate != null) btnEndDate.setText("End Date");
                        Toast.makeText(this, "End date reset because it was earlier than start date", Toast.LENGTH_SHORT).show();
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

                datePickerDialog.getDatePicker().setMinDate(today.getTimeInMillis());
                datePickerDialog.getDatePicker().setMaxDate(maxCal.getTimeInMillis());

                datePickerDialog.show();
            });
        }

        if (btnEndDate != null) {
            btnEndDate.setOnClickListener(v -> {
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                Calendar maxCal = Calendar.getInstance();
                maxCal.add(Calendar.MONTH, 3);

                Calendar cal = hasFilterEndDate ? filterEndDateCal : (hasFilterStartDate ? (Calendar) filterStartDateCal.clone() : Calendar.getInstance());
                DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                    Calendar selectedCal = Calendar.getInstance();
                    selectedCal.set(year, month, dayOfMonth, 0, 0, 0);
                    selectedCal.set(Calendar.MILLISECOND, 0);

                    if (hasFilterStartDate && selectedCal.before(filterStartDateCal)) {
                        Toast.makeText(this, "End date cannot be earlier than start date!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    filterEndDateCal.set(year, month, dayOfMonth, 0, 0, 0);
                    filterEndDateCal.set(Calendar.MILLISECOND, 0);
                    hasFilterEndDate = true;

                    String dateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", month + 1, dayOfMonth, year);
                    btnEndDate.setText(dateStr);
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

                long minTime = hasFilterStartDate ? filterStartDateCal.getTimeInMillis() : today.getTimeInMillis();
                datePickerDialog.getDatePicker().setMinDate(minTime);
                datePickerDialog.getDatePicker().setMaxDate(maxCal.getTimeInMillis());

                datePickerDialog.show();
            });
        }

        if (btnStartTime != null) {
            btnStartTime.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) hour12 = 12;
                    String amPm = (hourOfDay >= 12) ? "PM" : "AM";
                    String timeStr = String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm);

                    int selectedMinutes = hourOfDay * 60 + minute;
                    if (filterEndTimeMinutes != -1 && selectedMinutes > filterEndTimeMinutes) {
                        filterEndTimeMinutes = -1;
                        if (btnEndTime != null) btnEndTime.setText("End Time");
                        Toast.makeText(this, "End time reset because it was earlier than start time", Toast.LENGTH_SHORT).show();
                    }

                    filterStartTimeMinutes = selectedMinutes;
                    btnStartTime.setText(timeStr);
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false);
                timePickerDialog.show();
            });
        }

        if (btnEndTime != null) {
            btnEndTime.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                    int selectedMinutes = hourOfDay * 60 + minute;
                    if (filterStartTimeMinutes != -1 && selectedMinutes < filterStartTimeMinutes) {
                        Toast.makeText(this, "End time cannot be earlier than start time!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) hour12 = 12;
                    String amPm = (hourOfDay >= 12) ? "PM" : "AM";
                    String timeStr = String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm);

                    filterEndTimeMinutes = selectedMinutes;
                    btnEndTime.setText(timeStr);
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false);
                timePickerDialog.show();
            });
        }

        // Action Buttons
        Button btnCancelFilter = dialogView.findViewById(R.id.btnCancelFilter);
        Button btnApplyFilter = dialogView.findViewById(R.id.btnApplyFilter);

        if (btnCancelFilter != null) {
            btnCancelFilter.setOnClickListener(v -> dialog.dismiss());
        }
        if (btnApplyFilter != null) {
            btnApplyFilter.setOnClickListener(v -> {
                if (hasFilterStartDate && hasFilterEndDate && filterEndDateCal.before(filterStartDateCal)) {
                    Toast.makeText(this, "End date cannot be earlier than start date!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (filterStartTimeMinutes != -1 && filterEndTimeMinutes != -1 && filterEndTimeMinutes < filterStartTimeMinutes) {
                    Toast.makeText(this, "End time cannot be earlier than start time!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int maxKm = Integer.parseInt(
                        spCinemasWithin.getSelectedItem().toString().replace("km", "").trim());

                if (currentLocation == null) {
                    Toast.makeText(this, "Location not set, distance filter skipped", Toast.LENGTH_SHORT).show();
                }

                if (currentLocation != null) {
                    prefs.edit()
                            .putBoolean("use_location", true)
                            .putFloat("saved_lat", (float) currentLocation.getLatitude())
                            .putFloat("saved_lng", (float) currentLocation.getLongitude())
                            .apply();
                } else {
                    prefs.edit()
                            .putBoolean("use_location", false)
                            .apply();
                }

                prefs.edit()
                        .putBoolean("is_cinema_selected", true)
                        .putBoolean("filter_imax", cbImax != null && cbImax.isChecked())
                        .putBoolean("filter_agiant", cbAGiant != null && cbAGiant.isChecked())
                        .putBoolean("filter_4dx", cb4dx != null && cb4dx.isChecked())
                        .putBoolean("filter_screenx", cbScreenX != null && cbScreenX.isChecked())
                        .putBoolean("filter_regular", cbRegular != null && cbRegular.isChecked())
                        .putBoolean("filter_3d", cb3d != null && cb3d.isChecked())
                        .putBoolean("filter_sm", cbSM != null && cbSM.isChecked())
                        .putBoolean("filter_ayala", cbAyala != null && cbAyala.isChecked())
                        .putBoolean("filter_robinsons", cbRobinsons != null && cbRobinsons.isChecked())
                        .putInt("filter_max_km", maxKm)
                        .putString("filter_start_date", btnStartDate != null ? btnStartDate.getText().toString() : "Start Date")
                        .putString("filter_end_date", btnEndDate != null ? btnEndDate.getText().toString() : "End Date")
                        .putString("filter_start_time", btnStartTime != null ? btnStartTime.getText().toString() : "Start Time")
                        .putString("filter_end_time", btnEndTime != null ? btnEndTime.getText().toString() : "End Time")
                        .apply();

                loadScreeningsAndCinemasFromFirestore(currentMovie);
                checkCinemaSelectionAndRender();
                Toast.makeText(this, "Cinema filters applied!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkCinemaSelectionAndRender();
    }

    private void checkCinemaSelectionAndRender() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        boolean isCinemaSelected = prefs.getBoolean("is_cinema_selected", false);

        if (isCinemaSelected) {
            displayShowtimesData();
        } else {
            if (tvShowtimesEmpty != null) {
                tvShowtimesEmpty.setVisibility(View.GONE);
            }
            if (llDates != null) {
                llDates.setVisibility(View.GONE);
            }
            if (llShowtimes != null) {
                llShowtimes.setVisibility(View.GONE);
            }
        }
    }

    private void showMessage(String message) {
        tvShowtimesEmpty.setText(message);
        tvShowtimesEmpty.setVisibility(View.VISIBLE);
        llDates.setVisibility(View.GONE);
        llShowtimes.setVisibility(View.GONE);
    }

    private String parseExperience(Object obj) {
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            List<String> strList = new ArrayList<>();
            for (Object item : list) {
                if (item != null && !item.toString().trim().isEmpty()) {
                    strList.add(item.toString().trim());
                }
            }
            return TextUtils.join(", ", strList);
        }
        if (obj != null) {
            return obj.toString().trim();
        }
        return "";
    }

    private SimpleDateFormat phFormat(String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.ENGLISH);
        format.setTimeZone(PH_TZ);
        return format;
    }

    private long getStartMillis(DocumentSnapshot doc) {
        Object raw = doc.get("startTime");
        if (raw == null) raw = doc.get("starttime");

        if (raw instanceof Timestamp) return ((Timestamp) raw).toDate().getTime();
        if (raw instanceof Number) return ((Number) raw).longValue();

        Object rawDate = doc.get("date");
        if (raw instanceof String && rawDate instanceof String) {
            String[] patterns = {"yyyy-MM-dd h:mm a", "yyyy-MM-dd HH:mm"};
            for (String pattern : patterns) {
                try {
                    return phFormat(pattern).parse(rawDate + " " + raw).getTime();
                } catch (ParseException ignored) { }
            }
        }
        return -1L;
    }

    private String getDateKey(DocumentSnapshot doc) {
        Object raw = doc.get("date");
        if (raw instanceof String && !((String) raw).isEmpty()) return (String) raw;
        long millis = getStartMillis(doc);
        return millis < 0 ? "" : phFormat("yyyy-MM-dd").format(new Date(millis));
    }

    private String getCinemaId(DocumentSnapshot doc) {
        Object cinema = doc.get("cinema");
        return cinema != null ? String.valueOf(cinema) : "";
    }

    private String getCinemaName(String cinemaId) {
        DocumentSnapshot cDoc = cinemaDocsMap.get(cinemaId);
        if (cDoc != null && cDoc.get("name") != null) return String.valueOf(cDoc.get("name"));
        return cinemaId;
    }

    private String getCompany(String cinemaId) {
        DocumentSnapshot cDoc = cinemaDocsMap.get(cinemaId);
        if (cDoc != null && cDoc.get("company") != null) {
            String comp = String.valueOf(cDoc.get("company")).trim();
            if (!comp.isEmpty()) return comp;
        }

        String name = getCinemaName(cinemaId).trim();
        String id = cinemaId != null ? cinemaId.trim() : "";
        String idLower = id.toLowerCase(Locale.ENGLISH);
        String nameLower = name.toLowerCase(Locale.ENGLISH);

        // 1. Database name / ID / keyword matches (Ayala, SM, Robinsons)
        if (nameLower.contains("ayala") || idLower.contains("ayala") || AYALA_IDS.contains(idLower)) {
            return "Ayala";
        }
        if (name.startsWith("SM") || nameLower.contains("sm") || idLower.contains("sm")) {
            return "SM";
        }
        if ((!name.isEmpty() && name.charAt(0) == 'R') || (!id.isEmpty() && id.charAt(0) == 'R') || nameLower.contains("robinsons") || idLower.contains("robinsons")) {
            return "Robinsons";
        }

        // 2. Specific pattern criteria (1xxx -> Ayala, 4 numbers not starting with 1 -> SM)
        if (id.matches("^1\\d{3}$") || (id.startsWith("1") && id.length() == 4) || name.matches("^1\\d{3}.*")) {
            return "Ayala";
        }
        if (id.matches("^[^1]\\d{3}$") || name.matches("^[^1]\\d{3}.*")) {
            return "SM";
        }

        return "";
    }

    private String getExperience(DocumentSnapshot doc) {
        String experience = parseExperience(doc.get("experience"));
        if (TextUtils.isEmpty(experience)) {
            DocumentSnapshot cDoc = cinemaDocsMap.get(getCinemaId(doc));
            if (cDoc != null) experience = parseExperience(cDoc.get("experience"));
        }
        return experience;
    }

    private Double getDistanceKm(String cinemaId) {
        if (currentLocation == null) return null;
        DocumentSnapshot cDoc = cinemaDocsMap.get(cinemaId);
        if (cDoc == null) return null;

        Object lat = cDoc.get("latitude");
        Object lng = cDoc.get("longitude");
        if (!(lat instanceof Number) || !(lng instanceof Number)) return null;

        float[] out = new float[1];
        Location.distanceBetween(currentLocation.getLatitude(), currentLocation.getLongitude(),
                ((Number) lat).doubleValue(), ((Number) lng).doubleValue(), out);
        return (double) (out[0] / 1000f);
    }

    private List<DocumentSnapshot> getVisibleScreenings() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        boolean filterImax = prefs.getBoolean("filter_imax", false);
        boolean filterAGiant = prefs.getBoolean("filter_agiant", false);
        boolean filter4dx = prefs.getBoolean("filter_4dx", false);
        boolean filterScreenX = prefs.getBoolean("filter_screenx", false);
        boolean filterRegular = prefs.getBoolean("filter_regular", false);
        boolean filter3d = prefs.getBoolean("filter_3d", false);

        boolean filterSM = prefs.getBoolean("filter_sm", false);
        boolean filterAyala = prefs.getBoolean("filter_ayala", false);
        boolean filterRobinsons = prefs.getBoolean("filter_robinsons", false);

        boolean anyExperienceChecked = filterImax || filterAGiant || filter4dx || filterScreenX || filterRegular || filter3d;
        boolean anyCompanyChecked = filterSM || filterAyala || filterRobinsons;
        int maxKm = prefs.getInt("filter_max_km", 5);
        long now = System.currentTimeMillis();

        List<DocumentSnapshot> result = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        TreeSet<String> missingCinemaDocs = new TreeSet<>();
        int noTime = 0, past = 0, duplicates = 0;
        for (DocumentSnapshot doc : firestoreScreenings) {
            long startMillis = getStartMillis(doc);
            if (startMillis < 0) { noTime++; continue; }
            if (HIDE_PAST_SCREENINGS && startMillis < now) { past++; continue; }

            String cinemaId = getCinemaId(doc);
            if (!cinemaDocsMap.containsKey(cinemaId)) missingCinemaDocs.add(cinemaId);

            String seenKey = getCinemaName(cinemaId).toLowerCase(Locale.ENGLISH) + "|" + startMillis + "|" + getExperience(doc);
            if (!seen.add(seenKey)) { duplicates++; continue; }

            if (anyExperienceChecked) {
                String exp = getExperience(doc).toUpperCase(Locale.ENGLISH);
                if (exp.isEmpty()) exp = "REGULAR";
                boolean match = (filterImax && (exp.contains("IMAX") || exp.contains("A-MAX")))
                        || (filterAGiant && exp.contains("A-GIANT"))
                        || (filter4dx && exp.contains("4DX"))
                        || (filterScreenX && exp.contains("SCREENX"))
                        || (filterRegular && (exp.contains("REGULAR") || exp.equals("2D")))
                        || (filter3d && exp.contains("3D"));
                if (!match) continue;
            }

            if (anyCompanyChecked) {
                String company = getCompany(cinemaId);
                boolean match = (filterSM && company.equals("SM"))
                        || (filterAyala && company.equals("Ayala"))
                        || (filterRobinsons && company.equals("Robinsons"));
                if (!match) continue;
            }

            if (currentLocation != null) {
                Double distance = getDistanceKm(cinemaId);
                if (distance != null && distance > maxKm) continue;
            }

            result.add(doc);
        }
        Log.d("ShowtimesDebug", "total=" + firestoreScreenings.size() + ", noTime=" + noTime
                + ", past=" + past + ", duplicates=" + duplicates
                + ", filteredOut=" + (firestoreScreenings.size() - noTime - past - duplicates - result.size())
                + ", shown=" + result.size() + ", cinemasWithoutDoc=" + missingCinemaDocs);
        return result;
    }

    private void displayShowtimesData() {
        if (!screeningsLoaded) {
            showMessage("Loading showtimes...");
            return;
        }

        visibleScreenings = getVisibleScreenings();
        if (visibleScreenings.isEmpty()) {
            showMessage(firestoreScreenings.isEmpty()
                    ? "No screenings available for this movie."
                    : "No screenings match the selected filters.");
            return;
        }

        TreeSet<String> dates = new TreeSet<>();
        for (DocumentSnapshot doc : visibleScreenings) {
            String dateKey = getDateKey(doc);
            if (!dateKey.isEmpty()) dates.add(dateKey);
        }
        if (dates.isEmpty()) {
            showMessage("No screenings available for this movie.");
            return;
        }

        if (!dates.contains(selectedDateString)) {
            selectedDateString = dates.first();
        }

        tvShowtimesEmpty.setVisibility(View.GONE);
        llDates.setVisibility(View.VISIBLE);
        llShowtimes.setVisibility(View.VISIBLE);

        buildDateChips(new ArrayList<>(dates));
        renderFirestoreShowtimesForDate(selectedDateString);
    }

    private void buildDateChips(List<String> dateKeys) {
        llDates.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        SimpleDateFormat parser = phFormat("yyyy-MM-dd");
        SimpleDateFormat dayFormat = phFormat("EEE");
        SimpleDateFormat numFormat = phFormat("d");
        SimpleDateFormat monthFormat = phFormat("MMM");
        String todayKey = parser.format(new Date());

        for (String dateKey : dateKeys) {
            View dateChip = inflater.inflate(R.layout.item_date_chip, llDates, false);
            TextView tvDayName = dateChip.findViewById(R.id.tvDayName);
            TextView tvDayNumber = dateChip.findViewById(R.id.tvDayNumber);
            TextView tvMonth = dateChip.findViewById(R.id.tvMonth);

            Date date = null;
            try {
                date = parser.parse(dateKey);
            } catch (ParseException ignored) { }

            if (dateKey.equals(todayKey)) {
                tvDayName.setText("TODAY");
                tvDayNumber.setText("");
                tvMonth.setText("");
            } else if (date != null) {
                tvDayName.setText(dayFormat.format(date).toUpperCase(Locale.ENGLISH));
                tvDayNumber.setText(numFormat.format(date));
                tvMonth.setText(monthFormat.format(date).toUpperCase(Locale.ENGLISH));
            } else {
                tvDayName.setText(dateKey);
                tvDayNumber.setText("");
                tvMonth.setText("");
            }

            dateChip.setTag(dateKey);
            dateChip.setSelected(dateKey.equals(selectedDateString));
            dateChip.setOnClickListener(v -> {
                selectedDateString = dateKey;
                for (int j = 0; j < llDates.getChildCount(); j++) {
                    View child = llDates.getChildAt(j);
                    child.setSelected(dateKey.equals(child.getTag()));
                }
                renderFirestoreShowtimesForDate(dateKey);
            });

            llDates.addView(dateChip);
        }
    }

    private void renderFirestoreShowtimesForDate(String targetDate) {
        llShowtimes.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        SimpleDateFormat timeFormat = phFormat("h:mm a");

        Map<String, List<DocumentSnapshot>> groups = new LinkedHashMap<>();
        for (DocumentSnapshot doc : visibleScreenings) {
            if (!getDateKey(doc).equals(targetDate)) continue;
            String groupKey = getCinemaName(getCinemaId(doc)).toLowerCase(Locale.ENGLISH);
            List<DocumentSnapshot> list = groups.get(groupKey);
            if (list == null) {
                list = new ArrayList<>();
                groups.put(groupKey, list);
            }
            list.add(doc);
        }

        List<String> groupKeys = new ArrayList<>(groups.keySet());
        Collections.sort(groupKeys, (a, b) -> {
            Double distA = getDistanceKm(getCinemaId(groups.get(a).get(0)));
            Double distB = getDistanceKm(getCinemaId(groups.get(b).get(0)));
            int byDistance = Double.compare(distA != null ? distA : Double.MAX_VALUE,
                    distB != null ? distB : Double.MAX_VALUE);
            return byDistance != 0 ? byDistance : a.compareTo(b);
        });

        // Limit each company to at most 5 branches
        Map<String, Integer> companyBranchCount = new HashMap<>();
        List<String> limitedGroupKeys = new ArrayList<>();
        for (String groupKey : groupKeys) {
            List<DocumentSnapshot> sList = groups.get(groupKey);
            if (sList == null || sList.isEmpty()) continue;
            String cinemaId = getCinemaId(sList.get(0));
            String company = getCompany(cinemaId);
            if (company == null || company.isEmpty()) {
                company = "Other";
            }

            int count = companyBranchCount.getOrDefault(company, 0);
            if (count < 5) {
                companyBranchCount.put(company, count + 1);
                limitedGroupKeys.add(groupKey);
            }
        }
        groupKeys = limitedGroupKeys;

        if (MAX_CINEMAS_SHOWN > 0 && groupKeys.size() > MAX_CINEMAS_SHOWN) {
            groupKeys = new ArrayList<>(groupKeys.subList(0, MAX_CINEMAS_SHOWN));
        }

        if (groupKeys.isEmpty()) {
            showMessage("No screenings found for this date.");
            return;
        }

        for (String groupKey : groupKeys) {
            List<DocumentSnapshot> sList = groups.get(groupKey);
            if (sList == null || sList.isEmpty()) continue;

            Collections.sort(sList, (a, b) -> Long.compare(getStartMillis(a), getStartMillis(b)));

            String cinemaId = getCinemaId(sList.get(0));
            String cinemaName = getCinemaName(cinemaId);

            View cinemaView = inflater.inflate(R.layout.item_cinema_showtime, llShowtimes, false);
            TextView tvCinemaName = cinemaView.findViewById(R.id.tvCinemaName);
            TextView tvDistance = cinemaView.findViewById(R.id.tvDistance);
            LinearLayout llSlots = cinemaView.findViewById(R.id.llSlots);

            tvCinemaName.setText(cinemaName);

            Double distance = getDistanceKm(cinemaId);
            if (distance != null) {
                tvDistance.setText(String.format(Locale.getDefault(), "%.1f km away", distance));
            } else {
                tvDistance.setVisibility(View.GONE);
            }

            Cinema dummyCinema = new Cinema(cinemaName, "Regular", "", "", new String[]{});

            for (DocumentSnapshot doc : sList) {
                long startMillis = getStartMillis(doc);
                String time = timeFormat.format(new Date(startMillis));

                Object sold = doc.get("isSoldOut");
                boolean isSoldOut = (sold instanceof Boolean && (Boolean) sold)
                        || "true".equalsIgnoreCase(String.valueOf(sold));

                View slotView = inflater.inflate(R.layout.item_showtime_slot, llSlots, false);
                TextView tvTime = slotView.findViewById(R.id.tvTime);
                TextView tvSlotExperience = slotView.findViewById(R.id.tvExperience);
                ImageView ivPopcorn = slotView.findViewById(R.id.ivPopcorn);

                String label = isSoldOut ? time + " (Sold Out)" : time;
                String slotExperience = getExperience(doc);
                tvTime.setText(label);
                tvTime.setTextColor(isSoldOut ? Color.parseColor("#888888") : Color.BLACK);

                if (tvSlotExperience != null) {
                    if (!slotExperience.isEmpty()) {
                        tvSlotExperience.setText(slotExperience);
                        tvSlotExperience.setVisibility(View.VISIBLE);
                    } else {
                        tvSlotExperience.setVisibility(View.GONE);
                    }
                }

                final Screening screening = new Screening(currentMovie, dummyCinema, startMillis);

                if (ReminderManager.getInstance().hasReminder(screening)) {
                    ivPopcorn.setImageResource(R.drawable.ic_popcorn_selected);
                } else {
                    ivPopcorn.setImageResource(R.drawable.ic_popcorn_unselected);
                }

                if (isSoldOut) {
                    ivPopcorn.setEnabled(false);
                    ivPopcorn.setAlpha(0.3f);
                    llSlots.addView(slotView);
                    continue;
                }

                ivPopcorn.setOnClickListener(v -> {
                    if (ReminderManager.getInstance().hasReminder(screening)) {
                        ReminderManager.getInstance().removeReminder(screening);
                        ivPopcorn.setImageResource(R.drawable.ic_popcorn_unselected);
                        Toast.makeText(this, "Reminder removed for " + time, Toast.LENGTH_SHORT).show();
                    } else {
                        ReminderDialogs.showConfirmation(this, screening, () -> {
                            ivPopcorn.setImageResource(R.drawable.ic_popcorn_selected);
                        });
                    }
                });

                llSlots.addView(slotView);
            }

            llShowtimes.addView(cinemaView);
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
            return;
        }
        tvLocationStatus.setText("Getting location...");
        fusedLocationProviderClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        currentLocation = location;
                        tvLocationStatus.setText("Using location");
                        btnUseLocation.setText("Stop using location");
                    } else {
                        currentLocation = null;
                        tvLocationStatus.setText("Location not found");
                    }
                })
                .addOnFailureListener(e -> {
                    currentLocation = null;
                    tvLocationStatus.setText("Location not found");
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else if (tvLocationStatus != null) {
                tvLocationStatus.setText("Location not found");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (reviewsListener != null) {
            reviewsListener.remove();
        }
    }
}