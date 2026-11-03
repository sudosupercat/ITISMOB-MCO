package com.itismob.s03.group5.cinemoto;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MovieViewHolder extends RecyclerView.ViewHolder {

    private ImageView ivPoster;
    private TextView tvTitle;

    public MovieViewHolder(@NonNull View itemView) {
        super(itemView);

        this.ivPoster = itemView.findViewById(R.id.ivPoster);
        this.tvTitle = itemView.findViewById(R.id.tvTitle);
    }

    public void bindData(Movie movie) {
        this.ivPoster.setImageResource(movie.getImageId());
        this.tvTitle.setText(movie.getTitle());
    }
}