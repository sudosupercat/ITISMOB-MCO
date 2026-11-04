package com.itismob.s03.group5.cinemoto;

import android.view.View;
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