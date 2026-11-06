package com.itismob.s03.group5.cinemoto;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MovieAdapter extends RecyclerView.Adapter<MovieViewHolder> {

    private ArrayList<Movie> data;

    public MovieAdapter(ArrayList<Movie> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_movie_list, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = this.data.get(position);
        holder.bindData(movie);

        // Clicking a movie will open the movie details screen
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, MovieDetailsActivity.class);
            intent.putExtra("MOVIE_DATA", movie); //pass the movie object directly
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return this.data.size();
    }

    public void setFilteredList(ArrayList<Movie> filteredList) {
        this.data = filteredList;
        notifyDataSetChanged();
    }
}