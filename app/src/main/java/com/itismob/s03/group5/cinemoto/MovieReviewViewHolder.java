package com.itismob.s03.group5.cinemoto;

import android.app.AlertDialog;
import android.content.Context;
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

    public MovieReviewViewHolder(@NonNull View itemView) {
        super(itemView);
        this.tvMovieName = itemView.findViewById(R.id.tvMovieName);
        this.ivMovieRatingBar = itemView.findViewById(R.id.ivMovieRatingBar);
        this.tvMovieReviewDate = itemView.findViewById(R.id.tvMovieReviewDate);
        this.tvMovieReviewContent = itemView.findViewById(R.id.tvMovieReviewContent);
    }

    public void bindData(MovieReview review) {
        if (review.getMovie() != null) {
            this.tvMovieName.setText(review.getMovie().getTitle());
        }
        this.tvMovieReviewDate.setText(review.getDate());
        this.tvMovieReviewContent.setText(review.getContent());
        this.ivMovieRatingBar.setImageResource(getRatingDrawable(review.getStars()));

        // Show dialog with full review details when card is clicked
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
        TextView tvDialogContent = dialogView.findViewById(R.id.tvDialogContent);
        Button btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        if (tvDialogTitle != null && review.getMovie() != null) {
            tvDialogTitle.setText(review.getMovie().getTitle());
        }
        if (ivDialogRating != null) {
            ivDialogRating.setImageResource(getRatingDrawable(review.getStars()));
        }
        if (tvDialogDate != null) {
            tvDialogDate.setText(review.getDate());
        }
        if (tvDialogContent != null) {
            tvDialogContent.setText(review.getContent());
        }
        if (btnCloseDialog != null) {
            btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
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