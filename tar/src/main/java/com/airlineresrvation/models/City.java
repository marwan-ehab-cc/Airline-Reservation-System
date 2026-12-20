package com.airlineresrvation.models;

public class City {
    private final String name;
    private final String code;
    private final double x;  // Horizontal map position in km, positive to the right
    private final double y;  // Vertical map position in km, positive upwards

    public City(String name, String code, double x, double y) {
        this.name = name;
        this.code = code;
        this.x = x;
        this.y = y;
    }

    public String getName() { return name; }
    public String getCode() { return code; }
    public double getX() { return x; }
    public double getY() { return y; }

    // This is what appears in the From and To lists.
    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
