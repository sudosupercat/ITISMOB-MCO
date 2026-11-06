package com.itismob.s03.group5.cinemoto;

public class MovieReview {
    private Movie movie;
    private String content;
    private int stars;
    private String date;

    public MovieReview(Movie movie) {
        this.movie = movie;
    }

    public MovieReview(Movie movie, String content, int stars, String date) {
        this.movie = movie;
        this.content = content;
        this.stars = stars;
        this.date = date;
    }

    public Movie getMovie() {
        return movie;
    }

    public String getContent() {
        return content;
    }

    public int getStars() {
        return stars;
    }

    public String getDate() {
        return date;
    }
}