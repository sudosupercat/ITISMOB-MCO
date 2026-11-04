package com.itismob.s03.group5.cinemoto;

public class Cinema {
    private String name;
    private String experience;
    private String location;
    private String region;

    public Cinema(String name, String experience, String location, String region) {
        this.name = name;
        this.experience = experience;
        this.location = location;
        this.region = region;
    }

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

}
