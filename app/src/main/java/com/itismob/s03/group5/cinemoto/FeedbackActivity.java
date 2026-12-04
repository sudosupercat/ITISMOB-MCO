package com.itismob.s03.group5.cinemoto;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeedbackActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private boolean isCinemaReview = false;
    private String preselectedName = null;
    private int selectedRating = 0;
    private String encodedPhotoBase64 = "";

    private TextView tvHeaderTitle;
    private Spinner spinnerTarget;
    private ImageView[] starViews;
    private EditText etReview;
    private AppCompatButton btnAddPhoto, btnSubmit;
    private TextView btnRemovePhoto;
    private ImageView ivPhotoPreview;

    private final List<String> targetIds = new ArrayList<>();
    private final List<String> targetNames = new ArrayList<>();
    private ArrayAdapter<String> spinnerAdapter;

    private ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        isCinemaReview = getIntent().getBooleanExtra("isCinemaReview", false);
        preselectedName = getIntent().getStringExtra("targetName");

        initViews();
        setupPhotoPicker();
        setupStarListeners();
        loadDropdownTargets();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        spinnerTarget = findViewById(R.id.spinnerTarget);
        etReview = findViewById(R.id.etReview);
        btnAddPhoto = findViewById(R.id.btnAddPhoto);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);
        btnSubmit = findViewById(R.id.btnSubmit);

        tvHeaderTitle.setText(isCinemaReview ? "Cinema Review" : "Movie Review");

        starViews = new ImageView[]{
                findViewById(R.id.ivStar1),
                findViewById(R.id.ivStar2),
                findViewById(R.id.ivStar3),
                findViewById(R.id.ivStar4),
                findViewById(R.id.ivStar5)
        };

        spinnerAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, targetNames) {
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
        spinnerTarget.setAdapter(spinnerAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        btnAddPhoto.setOnClickListener(v ->
                pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build())
        );

        btnRemovePhoto.setOnClickListener(v -> {
            encodedPhotoBase64 = "";
            ivPhotoPreview.setImageDrawable(null);
            ivPhotoPreview.setVisibility(View.GONE);
            btnRemovePhoto.setVisibility(View.GONE);
            btnAddPhoto.setText("+ Add Photo");
        });
    }

    private void setupPhotoPicker() {
        pickMediaLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        processSelectedImage(uri);
                    }
                }
        );
    }

    private void processSelectedImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap original = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();

            if (original == null) {
                Toast.makeText(this, "Could not load selected image.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Resize to max 480px so Base64 stays ~25 KB (well under Firestore's 1 MB limit)
            int maxDim = 480;
            int width = original.getWidth();
            int height = original.getHeight();
            float scale = Math.min((float) maxDim / width, (float) maxDim / height);
            Bitmap resized = scale < 1.0f
                    ? Bitmap.createScaledBitmap(original, Math.round(width * scale), Math.round(height * scale), true)
                    : original;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resized.compress(Bitmap.CompressFormat.JPEG, 65, baos);
            encodedPhotoBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

            ivPhotoPreview.setImageBitmap(resized);
            ivPhotoPreview.setVisibility(View.VISIBLE);
            btnRemovePhoto.setVisibility(View.VISIBLE);
            btnAddPhoto.setText("Change Photo");
        } catch (Exception e) {
            Toast.makeText(this, "Error processing image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupStarListeners() {
        for (int i = 0; i < starViews.length; i++) {
            final int ratingValue = i + 1;
            starViews[i].setOnClickListener(v -> updateStarDisplay(ratingValue));
        }
    }

    private void updateStarDisplay(int rating) {
        selectedRating = rating;
        for (int i = 0; i < starViews.length; i++) {
            int color = (i < rating) ? Color.parseColor("#FFC107") : Color.parseColor("#CCCCCC");
            starViews[i].setColorFilter(color);
        }
    }

    private void loadDropdownTargets() {
        String collectionName = isCinemaReview ? "cinemas" : "movies";
        String nameField = isCinemaReview ? "name" : "title";

        targetIds.clear();
        targetNames.clear();
        targetIds.add("");
        targetNames.add(isCinemaReview ? "Select a Cinema..." : "Select a Movie...");

        db.collection(collectionName)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String label = doc.getString(nameField);
                        if (label != null && !label.trim().isEmpty()) {
                            targetIds.add(doc.getId());
                            targetNames.add(label);
                        }
                    }
                    spinnerAdapter.notifyDataSetChanged();

                    if (preselectedName != null) {
                        int index = targetNames.indexOf(preselectedName);
                        if (index > 0) spinnerTarget.setSelection(index);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load list: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void validateAndSubmit() {
        int selectedPos = spinnerTarget.getSelectedItemPosition();
        String comment = etReview.getText().toString().trim();

        if (selectedPos <= 0) {
            Toast.makeText(this,
                    isCinemaReview ? "Please select a cinema." : "Please select a movie.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedRating == 0) {
            Toast.makeText(this, "Please select a star rating (1 to 5).", Toast.LENGTH_SHORT).show();
            return;
        }

        if (comment.isEmpty()) {
            etReview.setError("Please write a review before submitting.");
            etReview.requestFocus();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to submit a review.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Saving...");

        String uid = currentUser.getUid();
        String targetId = targetIds.get(selectedPos);
        String targetName = targetNames.get(selectedPos);
        String cachedUsername = getSharedPreferences("CinemotoPrefs", MODE_PRIVATE)
                .getString("username", "");

        // Fetch reviewer's username from users/{uid} so Movie/Cinema Details & Profile display it directly
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {
                    String userName = userDoc.getString("userName");
                    if (userName == null || userName.trim().isEmpty()) {
                        userName = !cachedUsername.isEmpty() ? cachedUsername : currentUser.getEmail();
                    }

                    saveReviewDocument(uid, userName, targetId, targetName, comment);
                })
                .addOnFailureListener(e -> {
                    String fallback = !cachedUsername.isEmpty() ? cachedUsername : currentUser.getEmail();
                    saveReviewDocument(uid, fallback, targetId, targetName, comment);
                });
    }

    private void saveReviewDocument(String uid, String userName, String targetId, String targetName, String comment) {
        Map<String, Object> reviewData = new HashMap<>();
        reviewData.put("rating", selectedRating);
        reviewData.put("comment", comment);
        reviewData.put("createdAt", FieldValue.serverTimestamp());
        reviewData.put("userId", uid);
        reviewData.put("userName", userName);
        reviewData.put("photoBase64", encodedPhotoBase64);

        String targetCollection;
        if (isCinemaReview) {
            targetCollection = "cinema_reviews";
            reviewData.put("cinemaId", targetId);
            reviewData.put("cinemaName", targetName);
        } else {
            targetCollection = "movie_reviews";
            reviewData.put("movieId", targetId);
            reviewData.put("movieTitle", targetName);
        }

        db.collection(targetCollection)
                .add(reviewData)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Review submitted!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText("Submit");
                    Toast.makeText(this, "Failed to submit review: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}