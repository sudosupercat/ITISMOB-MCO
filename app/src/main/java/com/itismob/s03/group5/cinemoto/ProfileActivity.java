package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileUserName;
    private Button btnEditProfile;
    private Button btnLogout;
    private RecyclerView rvNotifications;
    private RecyclerView rvMovieReviews;
    private RecyclerView rvCinemaReviews;

    private LinearLayout btnBack;
    private LinearLayout btnEditAvatar;
    private ImageView btnDeleteNotification;
    private LinearLayout layoutNotification;
    private TextView btnAddReview;
    private LinearLayout llReviewsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Enable Action Bar Back Button (Option 2)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        initViews();
        setupRecyclerViews();
        setupClickListeners();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.profile, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.actionLogout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        tvProfileUserName = findViewById(R.id.tvProfileUserName);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        rvNotifications = findViewById(R.id.rvNotifications);
        rvMovieReviews = findViewById(R.id.rvMovieReviews);
        rvCinemaReviews = findViewById(R.id.rvCinemaReviews);

        // Fallback layout views
//        btnBack = findViewById(R.id.btnBack);
//        btnEditAvatar = findViewById(R.id.btnEditAvatar);
//        btnDeleteNotification = findViewById(R.id.btnDeleteNotification);
//        layoutNotification = findViewById(R.id.layoutNotification);
//        btnAddReview = findViewById(R.id.btnAddReview);
//        llReviewsContainer = findViewById(R.id.llReviewsContainer);
    }

    private void setupRecyclerViews() {
        if (rvNotifications != null) {
            rvNotifications.setLayoutManager(new LinearLayoutManager(this));
            rvNotifications.setAdapter(new NotificationAdapter(DataGenerator.generateNotificationData()));
        }

        if (rvMovieReviews != null) {
            rvMovieReviews.setLayoutManager(new LinearLayoutManager(this));
            rvMovieReviews.setAdapter(new MovieReviewAdapter(DataGenerator.generateMovieReviewData()));
        }

        if (rvCinemaReviews != null) {
            rvCinemaReviews.setLayoutManager(new LinearLayoutManager(this));
            rvCinemaReviews.setAdapter(new CinemaReviewAdapter(DataGenerator.generateCinemaReviewData()));
        }
    }

    private void setupClickListeners() {
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> showEditAvatarDialog());
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnEditAvatar != null) {
            btnEditAvatar.setOnClickListener(v -> showEditAvatarDialog());
        }

        if (btnDeleteNotification != null && layoutNotification != null) {
            btnDeleteNotification.setOnClickListener(v -> {
                layoutNotification.animate()
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction(() -> {
                            layoutNotification.setVisibility(View.GONE);
                            Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show();
                        });
            });
        }

        if (btnAddReview != null) {
            btnAddReview.setOnClickListener(v -> showAddReviewDialog());
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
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

    private void showAddReviewDialog() {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(40, 20, 40, 20);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Movie or Cinema Title");
        dialogLayout.addView(etTitle);

        final EditText etBody = new EditText(this);
        etBody.setHint("Write your review...");
        dialogLayout.addView(etBody);

        new AlertDialog.Builder(this)
                .setTitle("Add New Review")
                .setView(dialogLayout)
                .setPositiveButton("Add Review", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    if (!title.isEmpty()) {
                        Toast.makeText(this, "Review added!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}