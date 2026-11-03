package com.itismob.s03.group5.cinemoto;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MovieListActivity extends AppCompatActivity {

    private RecyclerView rvMovieList;
    private ArrayList<Movie> movie;
    private MovieAdapter adapter;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movie_list);
        searchView = findViewById(R.id.search_bar);
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint("Search by title");
        searchView.clearFocus();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.movie = DataGenerator.generateMovieData();

        this.rvMovieList = findViewById(R.id.rvMovieList);

        this.rvMovieList.setLayoutManager(new GridLayoutManager(this, 2));

        this.adapter = new MovieAdapter(this.movie);

        this.rvMovieList.setAdapter(adapter);


        //Search Bar Logic
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                searchText(movie, newText);
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
        });

    }

    private void searchText(ArrayList<Movie> movie, String newText) {
        ArrayList<Movie> filteredDataList = new ArrayList<Movie>();
        if (newText.isEmpty()) {
            filteredDataList.addAll(movie);
        } else {
            for (Movie m : movie) {
                if (m.getTitle().toLowerCase().contains(newText.toLowerCase())) {
                    filteredDataList.add(m);
                }
            }
        }
        adapter.setFilteredList(filteredDataList);
    }
}