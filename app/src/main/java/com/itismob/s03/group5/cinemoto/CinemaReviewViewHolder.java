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

public class CinemaReviewViewHolder extends RecyclerView.ViewHolder {

    private TextView tvCinemaName;
    private ImageView ivCinemaRatingBar;
    private TextView tvCinemaReviewDate;
    private TextView tvCinemaReviewContent;

    public CinemaReviewViewHolder(@NonNull View itemView) {
        super(itemView);
        this.tvCinemaName = itemView.findViewById(R.id.tvCinemaName);
        this.ivCinemaRatingBar = itemView.findViewById(R.id.ivCinemaRatingBar);
        this.tvCinemaReviewDate = itemView.findViewById(R.id.tvCinemaReviewDate);
        this.tvCinemaReviewContent = itemView.findViewById(R.id.tvCinemaReviewContent);
    }

    public void bindData(CinemaReview review) {
        if (review.getCinema() != null) {
            this.tvCinemaName.setText(review.getCinema().getName());
        }
        this.tvCinemaReviewDate.setText(review.getDate());
        this.tvCinemaReviewContent.setText(review.getContent());
        this.ivCinemaRatingBar.setImageResource(getRatingDrawable(review.getStars()));

        // Show dialog with full review details when card is clicked
        this.itemView.setOnClickListener(v -> showFullReviewDialog(v.getContext(), review));
    }

    private void showFullReviewDialog(Context context, CinemaReview review) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_review_detail, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View dialogContainer = dialogView.findViewById(R.id.dialogContainer);
        if (dialogContainer != null) {
            dialogContainer.setBackgroundResource(R.drawable.bg_review_card_green);
        }

        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        ImageView ivDialogRating = dialogView.findViewById(R.id.ivDialogRating);
        TextView tvDialogDate = dialogView.findViewById(R.id.tvDialogDate);
        TextView tvDialogContent = dialogView.findViewById(R.id.tvDialogContent);
        Button btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        if (tvDialogTitle != null && review.getCinema() != null) {
            tvDialogTitle.setText(review.getCinema().getName());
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