package com.airlineresrvation.models;

import java.time.LocalDateTime;
import java.util.List;

public class DiscountedFlight extends Flight {
    private final int offerPrice;

    public DiscountedFlight(String number, City from, City to, LocalDateTime departure,
                            int minutes, int regularPrice, List<Seat> seats, int offerPrice) {
        super(number, from, to, departure, minutes, regularPrice, seats);
        this.offerPrice = offerPrice;
    }

    @Override
    public int getPrice() {
        return offerPrice;
    }

    @Override
    public String getFareLabel() {
        int saving = super.getPrice() - offerPrice;
        return "Save $" + saving;
    }
}
