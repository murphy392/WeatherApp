package com.example.weather.model.current;

public class wind {
    private double speed;
    private int deg;
    private double gust;

    public double getGust() {
        return gust;
    }
    public void setGust(double gust) {
        this.gust = gust;
    }
    public double getSpeed() {
        return speed;
    }
    public void setSpeed(double speed) {
        this.speed = speed;
    }
    public int getDeg() {
        return deg;
    }
    public void setDeg(int deg) {
        this.deg = deg;
    }
}