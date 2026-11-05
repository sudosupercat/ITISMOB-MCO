package com.itismob.s03.group5.cinemoto;

import java.io.Serializable;

public class Movie implements Serializable {
    private int imageId;
    private String title;
    private String contentRating;
    private String genre;
    private String runtime;
    private String synopsis;
    private String director;
    private String cast;

    public Movie(int imageId, String title, String contentRating, String genre, String runtime, String synopsis, String director, String cast) {
        this.imageId = imageId;
        this.title = title;
        this.contentRating = contentRating;
        this.genre = genre;
        this.runtime = runtime;
        this.synopsis = synopsis;
        this.director = director;
        this.cast = cast;
    }

    public String getTitle() {
        return title;
    }

    public int getImageId() {
        return imageId;
    }

    public String getContentRating() {
        return contentRating;
    }

    public String getGenre() {
        return genre;
    }

    public String getRuntime() {
        return runtime;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public String getDirector() {
        return director;
    }

    public String getCast() {
        return cast;
    }
}
