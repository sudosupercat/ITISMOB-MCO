package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvProfileUserName;
    private Button btnEditProfile;
    private Button btnLogout;
    private TextView btnAddMovieReview;
    private TextView btnAddCinemaReview;
    private RecyclerView rvNotifications;
    private RecyclerView rvMovieReviews;
    private RecyclerView rvCinemaReviews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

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
        setupRecyclerViews();
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE);
        String username = prefs.getString("username", "Profile name");
        if (tvProfileUserName != null && username != null && !username.isEmpty()) {
            tvProfileUserName.setText(username);
        }
    }

    private void setupRecyclerViews() {
        if (rvNotifications != null) {
            rvNotifications.setLayoutManager(new LinearLayoutManager(this));
            ArrayList<Notification> notifications = ReminderManager.getInstance().getReminderNotifications();
            if (notifications.isEmpty()) {
                ReminderManager.getInstance().loadDemoData();
                notifications = ReminderManager.getInstance().getReminderNotifications();
            }
            rvNotifications.setAdapter(new NotificationAdapter(notifications));
        }

        if (rvMovieReviews != null) {
            rvMovieReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvMovieReviews.setAdapter(new MovieReviewAdapter(DataGenerator.generateMovieReviewData()));
        }

        if (rvCinemaReviews != null) {
            rvCinemaReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvCinemaReviews.setAdapter(new CinemaReviewAdapter(DataGenerator.generateCinemaReviewData()));
        }
    }

    private void setupClickListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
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
}