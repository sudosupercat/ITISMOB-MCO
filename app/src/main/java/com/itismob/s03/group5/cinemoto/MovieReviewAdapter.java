package com.itismob.s03.group5.cinemoto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MovieReviewAdapter extends RecyclerView.Adapter<MovieReviewViewHolder> {

    private ArrayList<MovieReview> data;

    public MovieReviewAdapter(ArrayList<MovieReview> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public MovieReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_movie_review, parent, false);
        return new MovieReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieReviewViewHolder holder, int position) {
        MovieReview review = this.data.get(position);
        holder.bindData(review);
    }

    @Override
    public int getItemCount() {
        return this.data == null ? 0 : this.data.size();
    }

    public void setFilteredList(ArrayList<MovieReview> filteredList) {
        this.data = filteredList;
        notifyDataSetChanged();
    }
}