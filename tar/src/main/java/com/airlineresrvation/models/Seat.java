package com.airlineresrvation.models;

public class Seat implements Bookable {
    public static final int ROWS = 10;
    public static final String LAYOUT = "ABC DEF"; // The space is the aisle.

    private final String number;
    private boolean taken;

    public Seat(String number, boolean taken) {
        this.number = number;
        this.taken = taken;
    }

    public String getNumber() { return number; }
    public boolean isTaken() { return taken; }

    @Override
    public boolean isAvailable() {
        return !taken;
    }

    public void reserve() {
        taken = true;
    }
}
