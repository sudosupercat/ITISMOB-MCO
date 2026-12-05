package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.google.firebase.firestore.SetOptions;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageView ivProfilePicture;
    private TextView tvProfileUserName;
    private Button btnEditProfile;
    private Button btnLogout;
    private TextView btnAddMovieReview;
    private TextView btnAddCinemaReview;
    private RecyclerView rvNotifications;
    private RecyclerView rvMovieReviews;
    private RecyclerView rvCinemaReviews;

    private ListenerRegistration movieReviewsListener;
    private ListenerRegistration cinemaReviewsListener;
    private final ArrayList<MovieReview> userMovieReviews = new ArrayList<>();
    private final ArrayList<CinemaReview> userCinemaReviews = new ArrayList<>();
    private MovieReviewAdapter movieReviewAdapter;
    private CinemaReviewAdapter cinemaReviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        try {
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build();
            FirebaseFirestore.getInstance().setFirestoreSettings(settings);
        } catch (IllegalStateException ignored) {
        }

        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(true);
        }

        setContentView(R.layout.activity_profile);

        View headerView = findViewById(R.id.header);
        if (headerView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(headerView, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        v.getPaddingLeft(),
                        bars.top,
                        v.getPaddingRight(),
                        v.getPaddingBottom()
                );
                return insets;
            });
        }

        initViews();
        setupRecyclerViews();
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        ivProfilePicture = findViewById(R.id.ivProfilePicture);
        tvProfileUserName = findViewById(R.id.tvProfileUserName);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddMovieReview = findViewById(R.id.btnAddMovieReview);
        btnAddCinemaReview = findViewById(R.id.btnAddCinemaReview);
        rvNotifications = findViewById(R.id.rvNotifications);
        rvMovieReviews = findViewById(R.id.rvMovieReviews);
        rvCinemaReviews = findViewById(R.id.rvCinemaReviews);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
        refreshNotifications();
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        String username = prefs.getString("username", "Profile name");
        if (tvProfileUserName != null && username != null && !username.isEmpty()) {
            tvProfileUserName.setText(username);
        }

        int pfpIndex = prefs.getInt("profile_picture_index", 0);
        if (pfpIndex >= 1 && pfpIndex <= 10) {
            int resId = getResources().getIdentifier("pfp_" + pfpIndex, "drawable", getPackageName());
            if (resId != 0 && ivProfilePicture != null) {
                ivProfilePicture.setImageResource(resId);
            }
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            FirebaseFirestore.getInstance().collection("users").document(currentUser.getUid()).get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            Long idx = snapshot.getLong("profilePictureIndex");
                            if (idx != null) {
                                int index = idx.intValue();
                                prefs.edit().putInt("profile_picture_index", index).apply();
                                if (index >= 1 && index <= 10 && ivProfilePicture != null) {
                                    int resId = getResources().getIdentifier("pfp_" + index, "drawable", getPackageName());
                                    if (resId != 0) {
                                        ivProfilePicture.setImageResource(resId);
                                    }
                                }
                            }
                        }
                    });
        }
    }

    private void showProfilePicturePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_profile_picture_picker, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        GridView gvProfilePictures = dialogView.findViewById(R.id.gvProfilePictures);
        if (gvProfilePictures != null) {
            List<Integer> pfpIndices = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                pfpIndices.add(i);
            }

            BaseAdapter adapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return pfpIndices.size();
                }

                @Override
                public Object getItem(int position) {
                    return pfpIndices.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ImageView imageView;
                    if (convertView == null) {
                        imageView = (ImageView) getLayoutInflater().inflate(R.layout.item_profile_picture, parent, false);
                    } else {
                        imageView = (ImageView) convertView;
                    }
                    int index = pfpIndices.get(position);
                    int resId = getResources().getIdentifier("pfp_" + index, "drawable", getPackageName());
                    if (resId != 0) {
                        imageView.setImageResource(resId);
                    }
                    return imageView;
                }
            };

            gvProfilePictures.setAdapter(adapter);
            gvProfilePictures.setOnItemClickListener((parent, view, position, id) -> {
                int selectedIndex = pfpIndices.get(position);
                SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                prefs.edit().putInt("profile_picture_index", selectedIndex).apply();

                int resId = getResources().getIdentifier("pfp_" + selectedIndex, "drawable", getPackageName());
                if (resId != 0 && ivProfilePicture != null) {
                    ivProfilePicture.setImageResource(resId);
                }

                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser != null) {
                    FirebaseFirestore.getInstance().collection("users").document(currentUser.getUid())
                            .update("profilePictureIndex", selectedIndex)
                            .addOnFailureListener(e -> {
                                FirebaseFirestore.getInstance().collection("users").document(currentUser.getUid())
                                        .set(Collections.singletonMap("profilePictureIndex", selectedIndex), SetOptions.merge());
                            });
                }

                Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        Button btnCancelPfp = dialogView.findViewById(R.id.btnCancelPfp);
        if (btnCancelPfp != null) {
            btnCancelPfp.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void setupRecyclerViews() {
        if (rvNotifications != null) {
            rvNotifications.setLayoutManager(new LinearLayoutManager(this));
            refreshNotifications();
        }

        if (rvMovieReviews != null) {
            rvMovieReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            movieReviewAdapter = new MovieReviewAdapter(userMovieReviews);
            rvMovieReviews.setAdapter(movieReviewAdapter);
        }

        if (rvCinemaReviews != null) {
            rvCinemaReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            cinemaReviewAdapter = new CinemaReviewAdapter(userCinemaReviews);
            rvCinemaReviews.setAdapter(cinemaReviewAdapter);
        }
    }

    private void refreshNotifications() {
        if (rvNotifications == null) return;
        ArrayList<Notification> notifications = ReminderManager.getInstance().getReminderNotifications();
        if (notifications.isEmpty()) {
            ReminderManager.getInstance().loadDemoData();
            notifications = ReminderManager.getInstance().getReminderNotifications();
        }
        rvNotifications.setAdapter(new NotificationAdapter(notifications));
    }

    private void listenForUserReviews() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("'Reviewed on' dd MMM yyyy", Locale.ENGLISH);

        movieReviewsListener = db.collection("movie_reviews")
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    List<DocumentSnapshot> docs = new ArrayList<>(snapshots.getDocuments());
                    Collections.sort(docs, (a, b) -> {
                        Timestamp t1 = a.getTimestamp("createdAt");
                        Timestamp t2 = b.getTimestamp("createdAt");
                        long m1 = t1 != null ? t1.toDate().getTime() : 0L;
                        long m2 = t2 != null ? t2.toDate().getTime() : 0L;
                        return Long.compare(m2, m1);
                    });

                    userMovieReviews.clear();
                    for (DocumentSnapshot doc : docs) {
                        String title = doc.getString("movieTitle");
                        String comment = doc.getString("comment");
                        Long ratingLong = doc.getLong("rating");
                        int stars = ratingLong != null ? ratingLong.intValue() : 5;
                        Timestamp ts = doc.getTimestamp("createdAt");
                        String dateStr = ts != null ? sdf.format(ts.toDate()) : "Reviewed recently";

                        Movie movie = new Movie(0, title != null ? title : "Movie", "", "", "", "", "", "");
                        MovieReview review = new MovieReview(movie, comment != null ? comment : "", stars, dateStr);
                        review.setPhotoBase64(doc.getString("photoBase64"));
                        review.setUserName(doc.getString("userName"));
                        userMovieReviews.add(review);
                    }
                    if (movieReviewAdapter != null) {
                        movieReviewAdapter.notifyDataSetChanged();
                    }
                });

        cinemaReviewsListener = db.collection("cinema_reviews")
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    List<DocumentSnapshot> docs = new ArrayList<>(snapshots.getDocuments());
                    Collections.sort(docs, (a, b) -> {
                        Timestamp t1 = a.getTimestamp("createdAt");
                        Timestamp t2 = b.getTimestamp("createdAt");
                        long m1 = t1 != null ? t1.toDate().getTime() : 0L;
                        long m2 = t2 != null ? t2.toDate().getTime() : 0L;
                        return Long.compare(m2, m1);
                    });

                    userCinemaReviews.clear();
                    for (DocumentSnapshot doc : docs) {
                        String cinemaName = doc.getString("cinemaName");
                        String comment = doc.getString("comment");
                        Long ratingLong = doc.getLong("rating");
                        int stars = ratingLong != null ? ratingLong.intValue() : 5;
                        Timestamp ts = doc.getTimestamp("createdAt");
                        String dateStr = ts != null ? sdf.format(ts.toDate()) : "Reviewed recently";

                        Cinema cinema = new Cinema(cinemaName != null ? cinemaName : "Cinema", "", "", "", new String[]{});
                        CinemaReview review = new CinemaReview(cinema, comment != null ? comment : "", stars, dateStr);
                        review.setPhotoBase64(doc.getString("photoBase64"));
                        review.setUserName(doc.getString("userName"));
                        userCinemaReviews.add(review);
                    }
                    if (cinemaReviewAdapter != null) {
                        cinemaReviewAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void setupClickListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (ivProfilePicture != null) {
            ivProfilePicture.setOnClickListener(v -> showProfilePicturePickerDialog());
        }

        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                startActivity(intent);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }

        if (btnAddMovieReview != null) {
            btnAddMovieReview.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, FeedbackActivity.class);
                intent.putExtra("isCinemaReview", false);
                startActivity(intent);
            });
        }

        if (btnAddCinemaReview != null) {
            btnAddCinemaReview.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, FeedbackActivity.class);
                intent.putExtra("isCinemaReview", true);
                startActivity(intent);
            });
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();

                    SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean("is_logged_in", false)
                            .remove("username")
                            .apply();

                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditAvatarDialog() {
        String[] options = {"Choose from Gallery", "Take a Photo", "Remove Profile Picture"};
        new AlertDialog.Builder(this)
                .setTitle("Update Profile Picture")
                .setItems(options, (dialog, which) ->
                        Toast.makeText(this, options[which] + " selected", Toast.LENGTH_SHORT).show()
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddReviewDialog(String reviewType) {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(40, 20, 40, 20);

        final EditText etTitle = new EditText(this);
        etTitle.setHint(reviewType.contains("Movie") ? "Movie Title" : "Cinema Name");
        dialogLayout.addView(etTitle);

        final EditText etBody = new EditText(this);
        etBody.setHint("Write your review...");
        dialogLayout.addView(etBody);

        new AlertDialog.Builder(this)
                .setTitle("Add New " + reviewType)
                .setView(dialogLayout)
                .setPositiveButton("Add Review", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    if (!title.isEmpty()) {
                        Toast.makeText(this, reviewType + " added!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenForUserReviews();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (movieReviewsListener != null) {
            movieReviewsListener.remove();
            movieReviewsListener = null;
        }
        if (cinemaReviewsListener != null) {
            cinemaReviewsListener.remove();
            cinemaReviewsListener = null;
        }
    }
}