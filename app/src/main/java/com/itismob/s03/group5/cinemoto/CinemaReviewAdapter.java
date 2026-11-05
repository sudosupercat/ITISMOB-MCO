package com.itismob.s03.group5.cinemoto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CinemaReviewAdapter extends RecyclerView.Adapter<CinemaReviewViewHolder> {

    private ArrayList<CinemaReview> data;

    public CinemaReviewAdapter(ArrayList<CinemaReview> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public CinemaReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_cinema_review, parent, false);
        return new CinemaReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CinemaReviewViewHolder holder, int position) {
        CinemaReview review = this.data.get(position);
        holder.bindData(review);
    }

    @Override
    public int getItemCount() {
        return this.data == null ? 0 : this.data.size();
    }

    public void setFilteredList(ArrayList<CinemaReview> filteredList) {
        this.data = filteredList;
        notifyDataSetChanged();
    }
}