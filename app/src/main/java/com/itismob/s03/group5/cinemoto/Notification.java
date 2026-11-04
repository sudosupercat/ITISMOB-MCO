package com.itismob.s03.group5.cinemoto;

public class Notification {
    private String movieName;
    private String cinemaName;
    private String dateTime;

    public Notification(String movieName, String cinemaName, String dateTime) {
        this.movieName = movieName;
        this.cinemaName = cinemaName;
        this.dateTime = dateTime;
    }

    public String getMovieName() {
        return movieName;
    }

    public String getCinemaName() {
        return cinemaName;
    }

    public String getDateTime() {
        return dateTime;
    }
}