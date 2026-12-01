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
    private String id;
    private String posterUrl;

    public Movie() {

    }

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

    public String getId() {
        return id;
    }
    public String getPosterUrl() {
        return posterUrl;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public void setContentRating(String contentRating) {
        this.contentRating = contentRating;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setRuntime(String runtime) {
        this.runtime = runtime;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public void setCast(String cast) {
        this.cast = cast;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }
}
