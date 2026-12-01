package com.itismob.s03.group5.cinemoto;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

public class MovieViewHolder extends RecyclerView.ViewHolder {

    private ImageView ivPoster;
    private TextView tvTitle;

    public MovieViewHolder(@NonNull View itemView) {
        super(itemView);

        this.ivPoster = itemView.findViewById(R.id.ivPoster);
        this.tvTitle = itemView.findViewById(R.id.tvTitle);
    }

    public void bindData(Movie movie) {
        String url = movie.getPosterUrl();
        if (url != null && !url.isEmpty()) {
            Glide.with(itemView.getContext())
                    .load(url)
                    .into(this.ivPoster);
        } else {
            Glide.with(itemView.getContext()).clear(this.ivPoster);
            this.ivPoster.setImageResource(R.drawable.poster_no_poster);
        }
        this.tvTitle.setText(movie.getTitle());
    }
}