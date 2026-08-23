package com.example.weather.model.geo.reverse_lookup;

public class ReverseLocation {
    private String name;
    private ReverseLocalNames[] local_names;
    private double lat;
    private double lon;
    private String country;
    private String state;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public ReverseLocalNames[] getLocal_names() {
        return local_names;
    }
    public void setLocal_names(ReverseLocalNames[] local_names) {
        this.local_names = local_names;
    }
    public double getLat() {
        return lat;
    }
    public void setLat(double lat) {
        this.lat = lat;
    }
    public double getLon() {
        return lon;
    }
    public void setLon(double lon) {
        this.lon = lon;
    }
    public String getCountry() {
        return country;
    }
    public void setCountry(String country) {
        this.country = country;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }


}