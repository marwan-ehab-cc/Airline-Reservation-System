package com.airlineresrvation.models;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Flight implements Bookable, Comparable<Flight> {
    private final String number;
    private final City from;
    private final City to;
    private final LocalDateTime departure;
    private final int minutes;
    private final int price;
    private final List<Seat> seats;

    public Flight(String number, City from, City to, LocalDateTime departure,
                  int minutes, int price, List<Seat> seats) {
        this.number = number;
        this.from = from;
        this.to = to;
        this.departure = departure;
        this.minutes = minutes;
        this.price = price;
        this.seats = seats;
    }

    public String getNumber() { return number; }
    public City getFrom() { return from; }
    public City getTo() { return to; }
    public LocalDateTime getDeparture() { return departure; }
    public LocalDateTime getArrival() { return departure.plusMinutes(minutes); }
    public int getMinutes() { return minutes; }
    public int getPrice() { return price; }
    public List<Seat> getSeats() { return seats; }

    public String getFareLabel() { return "Standard"; }

    @Override
    public boolean isAvailable() {
        return departure.isAfter(LocalDateTime.now()) && countFreeSeats() > 0;
    }

    // Compare the price the passenger pays. Earlier departures win a tie.
    @Override
    public int compareTo(Flight other) {
        int byPrice = Integer.compare(getPrice(), other.getPrice());
        if (byPrice != 0) return byPrice;
        return departure.compareTo(other.getDeparture());
    }

    // A late flight can arrive on a different date, even if it lasts only an hour.
    public long getDaysAfterDeparture() {
        return ChronoUnit.DAYS.between(departure.toLocalDate(), getArrival().toLocalDate());
    }

    public int countFreeSeats() {
        int free = 0;
        for (Seat seat : seats) {
            if (seat.isAvailable()) {
                free++;
            }
        }
        return free;
    }
}
