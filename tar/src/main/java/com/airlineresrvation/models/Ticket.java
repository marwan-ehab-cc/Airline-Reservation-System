package com.airlineresrvation.models;

public class Ticket {
    private final String reference;
    private final String passenger;
    private final Flight flight;
    private final Seat seat;

    public Ticket(String reference, String passenger, Flight flight, Seat seat) {
        this.reference = reference;
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
    }

    public String getReference() { return reference; }
    public String getPassenger() { return passenger; }
    public Flight getFlight() { return flight; }
    public Seat getSeat() { return seat; }
}
