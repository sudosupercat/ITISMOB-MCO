package com.itismob.s03.group5.cinemoto;

public class Cinema {
    private String name;
    private String experience;
    private String location;
    private String region;
    private String[] showtimes;
    private double latitude;
    private double longitude;
    private float distanceKm;

    public Cinema(String name, String experience, String location, String region, String[] showtimes) {
        this.name = name;
        this.experience = experience;
        this.location = location;
        this.region = region;
        this.showtimes = showtimes;
    }

    //Getters
    public String getName() {
        return name;
    }

    public String getExperience() {
        return experience;
    }

    public String getLocation() {
        return location;
    }

    public String getRegion() {
        return region;
    }
    public String[] getShowtimes() {return showtimes; }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public float getDistanceKm() {
        return distanceKm;
    }

    //Setters
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setDistanceKm(float d) {
        this.distanceKm = d;
    }
    public void setCoordinates(double latitude, double longitude) {
        this.latitude = latitude; this.longitude = longitude;
    }
}
