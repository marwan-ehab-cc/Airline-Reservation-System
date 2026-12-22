package com.airlineresrvation.models;

// Each class decides what makes it available for booking.
public interface Bookable {
    boolean isAvailable();
}
