package com.example.weather.model.current;

public class response {
    private coord coord;
    private weather[] weather;
    private main main;
    private base base;
    private int visibility;
    private wind[] wind;
    private rain[] rain;
    private clouds[] clouds;
    private int dt;
    private sys[] sys;
    private int timezone;
    private int id;
    private String name;
    private int cod;

    public coord getCoord() {
        return coord;
    }
    public void setCoord(coord coord) {
        this.coord = coord;
    }
    public weather[] getWeather() {
        return weather;
    }
    public void setWeather(weather[] weather) {
        this.weather = weather;
    }
    public main getMain() {
        return main;
    }
    public void setMain(main main) {
        this.main = main;
    }
    public base getBase() {
        return base;
    }
    public void setBase(base base) {
        this.base = base;
    }
    public int getVisibility() {
        return visibility;
    }
    public void setVisibility(int visibility) {
        this.visibility = visibility;
    }
    public wind[] getWind() {
        return wind;
    }
    public void setWind(wind[] wind) {
        this.wind = wind;
    }
    public rain[] getRain() {
        return rain;
    }
    public void setRain(rain[] rain) {
        this.rain = rain;
    }
    public clouds[] getClouds() {
        return clouds;
    }
    public void setClouds(clouds[] clouds) {
        this.clouds = clouds;
    }
    public int getDt() {
        return dt;
    }
    public void setDt(int dt) {
        this.dt = dt;
    }
    public sys[] getSys() {
        return sys;
    }
    public void setSys(sys[] sys) {
        this.sys = sys;
    }
    public int getTimezone() {
        return timezone;
    }
    public void setTimezone(int timezone) {
        this.timezone = timezone;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getCod() {
        return cod;
    }
    public void setCod(int cod) {
        this.cod = cod;
    }

   
}