package com.itismob.s03.group5.cinemoto;

public class MovieReview {
    private Movie movie;
    private String content;
    private int stars;
    private String date;
    private String photoBase64;
    private String userName;

    public MovieReview(Movie movie) {
        this.movie = movie;
    }

    public MovieReview(Movie movie, String content, int stars, String date) {
        this.movie = movie;
        this.content = content;
        this.stars = stars;
        this.date = date;
    }

    public Movie getMovie() { return movie; }
    public String getContent() { return content; }
    public int getStars() { return stars; }
    public String getDate() { return date; }

    public String getPhotoBase64() { return photoBase64; }
    public void setPhotoBase64(String photoBase64) { this.photoBase64 = photoBase64; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}