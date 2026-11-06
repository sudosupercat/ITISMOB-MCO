package com.itismob.s03.group5.cinemoto;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class MovieListActivity extends AppCompatActivity {

    private RecyclerView rvMovieList;
    private ArrayList<Movie> movie;
    private MovieAdapter adapter;
    private SearchView searchView;
    private CircleImageView profile_image;
    private ImageView ivFilters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movie_list);
        searchView = findViewById(R.id.search_bar);
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint("Search by title");
        searchView.clearFocus();
        View header = findViewById(R.id.header);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });

        this.movie = DataGenerator.generateMovieData();

        this.rvMovieList = findViewById(R.id.rvMovieList);

        this.rvMovieList.setLayoutManager(new GridLayoutManager(this, 2));

        this.adapter = new MovieAdapter(this.movie);

        this.rvMovieList.setAdapter(adapter);

        //Clicking the profile image will lead to the Profile Activity
        profile_image = findViewById(R.id.profile_image);

        profile_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MovieListActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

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

        //Clicking the Filter image will lead to Filter Activity
        ivFilters = findViewById(R.id.ivFilters);

//        ivFilters.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MovieListActivity.this, FilterActivity.class);
//                startActivity(intent);
//            }
//        });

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