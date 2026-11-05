package com.itismob.s03.group5.cinemoto;

import android.view.View;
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