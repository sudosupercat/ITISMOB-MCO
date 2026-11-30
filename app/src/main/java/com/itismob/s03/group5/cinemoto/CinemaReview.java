package com.itismob.s03.group5.cinemoto;

public class CinemaReview {
    private Cinema cinema;
    private String content;
    private int stars;
    private String date;
    private String photoBase64;
    private String userName;

    public CinemaReview(Cinema cinema) {
        this.cinema = cinema;
    }

    public CinemaReview(Cinema cinema, String content, int stars, String date) {
        this.cinema = cinema;
        this.content = content;
        this.stars = stars;
        this.date = date;
    }

    public Cinema getCinema() { return cinema; }
    public String getContent() { return content; }
    public int getStars() { return stars; }
    public String getDate() { return date; }

    public String getPhotoBase64() { return photoBase64; }
    public void setPhotoBase64(String photoBase64) { this.photoBase64 = photoBase64; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}