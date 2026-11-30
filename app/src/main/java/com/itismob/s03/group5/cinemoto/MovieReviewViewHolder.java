package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MovieReviewViewHolder extends RecyclerView.ViewHolder {

    private TextView tvMovieName;
    private ImageView ivMovieRatingBar;
    private TextView tvMovieReviewDate;
    private TextView tvMovieReviewContent;
    private ImageView ivReviewPhoto;

    public MovieReviewViewHolder(@NonNull View itemView) {
        super(itemView);
        this.tvMovieName = itemView.findViewById(R.id.tvMovieName);
        this.ivMovieRatingBar = itemView.findViewById(R.id.ivMovieRatingBar);
        this.tvMovieReviewDate = itemView.findViewById(R.id.tvMovieReviewDate);
        this.tvMovieReviewContent = itemView.findViewById(R.id.tvMovieReviewContent);
        this.ivReviewPhoto = itemView.findViewById(R.id.ivReviewPhoto);
    }

    public void bindData(MovieReview review) {
        if (review.getMovie() != null) {
            this.tvMovieName.setText(review.getMovie().getTitle());
        }

        String meta = review.getDate() != null ? review.getDate() : "";
        if (review.getUserName() != null && !review.getUserName().isEmpty()) {
            meta += " • by " + review.getUserName();
        }
        this.tvMovieReviewDate.setText(meta);
        this.tvMovieReviewContent.setText(review.getContent());
        this.ivMovieRatingBar.setImageResource(getRatingDrawable(review.getStars()));

        bindBase64Image(this.ivReviewPhoto, review.getPhotoBase64());

        this.itemView.setOnClickListener(v -> showFullReviewDialog(v.getContext(), review));
    }

    private void showFullReviewDialog(Context context, MovieReview review) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_review_detail, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View dialogContainer = dialogView.findViewById(R.id.dialogContainer);
        if (dialogContainer != null) {
            dialogContainer.setBackgroundResource(R.drawable.bg_review_card_dark);
        }

        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        ImageView ivDialogRating = dialogView.findViewById(R.id.ivDialogRating);
        TextView tvDialogDate = dialogView.findViewById(R.id.tvDialogDate);
        ImageView ivDialogPhoto = dialogView.findViewById(R.id.ivDialogPhoto);
        TextView tvDialogContent = dialogView.findViewById(R.id.tvDialogContent);
        Button btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        if (tvDialogTitle != null && review.getMovie() != null) {
            tvDialogTitle.setText(review.getMovie().getTitle());
        }
        if (ivDialogRating != null) {
            ivDialogRating.setImageResource(getRatingDrawable(review.getStars()));
        }
        if (tvDialogDate != null) {
            String meta = review.getDate() != null ? review.getDate() : "";
            if (review.getUserName() != null && !review.getUserName().isEmpty()) {
                meta += " • by " + review.getUserName();
            }
            tvDialogDate.setText(meta);
        }
        bindBase64Image(ivDialogPhoto, review.getPhotoBase64());

        if (tvDialogContent != null) {
            tvDialogContent.setText(review.getContent());
        }
        if (btnCloseDialog != null) {
            btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void bindBase64Image(ImageView imageView, String photoBase64) {
        if (imageView == null) return;
        if (photoBase64 != null && !photoBase64.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(photoBase64, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp != null) {
                    imageView.setImageBitmap(bmp);
                    imageView.setVisibility(View.VISIBLE);
                    return;
                }
            } catch (Exception ignored) { }
        }
        imageView.setImageDrawable(null);
        imageView.setVisibility(View.GONE);
    }

    private int getRatingDrawable(int stars) {
        switch (stars) {
            case 0: return R.drawable.ic_rating_0;
            case 1: return R.drawable.ic_rating_1;
            case 2: return R.drawable.ic_rating_2;
            case 3: return R.drawable.ic_rating_3;
            case 4: return R.drawable.ic_rating_4;
            case 5: default: return R.drawable.ic_rating_5;
        }
    }
}