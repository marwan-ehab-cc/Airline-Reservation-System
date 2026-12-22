package com.airlineresrvation;

import com.airlineresrvation.models.*;
import com.airlineresrvation.service.AirlineService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Run this class to check the service without opening a window.
public class BookingCheck {
    public static void main(String[] args) throws Exception {
        AirlineService service = new AirlineService();
        City from = service.findCity("CAI");
        City to = service.findCity("IST");
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // A triangle with sides of 3 and 4 km has a diagonal of 5 km.
        City a = new City("Point A", "AAA", -2, 1);
        City b = new City("Point B", "BBB", 1, 5);
        check(service.distanceKm(a, b) == 5, "Incorrect diagonal distance");
        check(service.distanceKm(a, a) == 0, "A city is zero km from itself");
        check(service.distanceKm(from, to) == 1235, "Check the coordinates in cities.csv");
        check(service.distanceKm(to, from) == 1235, "Return distance should match");
        check(service.price(from, to, 0) == 101, "Check the Cairo to Istanbul offer");

        List<Flight> flights = service.search(from, to, tomorrow);
        check(flights.size() == 10, "Expected ten flights");
        check(service.discount(from, to) == 15, "Incorrect discount");
        checkOrder(flights);
        check(flights.get(0) instanceof DiscountedFlight, "Expected an offer from Cairo");
        List<Flight> regular = service.search(to, from, tomorrow);
        checkOrder(regular);
        check(regular.get(0).getFareLabel().equals("Standard"), "Unexpected return offer");

        // Put both kinds in one list. The discounted price must win.
        Flight standard = new Flight("A", from, to, tomorrow.atTime(8, 0),
                125, 110, new ArrayList<>());
        Flight offer = new DiscountedFlight("B", from, to, tomorrow.atTime(11, 0),
                125, 120, new ArrayList<>(), 102);
        List<Flight> example = new ArrayList<>();
        example.add(standard);
        example.add(offer);
        Collections.sort(example);
        check(example.get(0) == offer, "Sort should use the discounted price");
        check(offer.getFareLabel().equals("Save $18"), "Incorrect saving");
        check(!standard.isAvailable(), "A flight without seats should be unavailable");

        int lowestPrice = service.price(from, to, 0);
        check(flights.get(0).getPrice() == lowestPrice, "Offer should come first");
        for (Flight flight : flights) {
            check(flight.getSeats().size() == 60, "Incorrect seat count");
            check(flight.getPrice() >= lowestPrice, "Fare below minimum");
        }

        Flight first = flights.get(0);
        int freeBefore = first.countFreeSeats();
        for (Seat seat : first.getSeats()) {
            if (!seat.isTaken()) {
                Ticket ticket = service.pay(first, seat, "Test Passenger");
                check(ticket.getSeat() == seat, "Incorrect seat on ticket");
                Bookable bookedSeat = seat;
                check(!bookedSeat.isAvailable(), "Seat is still available");
                check(ticket.getFlight().getPrice() == lowestPrice, "Ticket price changed");
                try {
                    service.pay(first, seat, "Second Passenger");
                    throw new AssertionError("A seat was sold twice");
                } catch (IllegalArgumentException expected) {
                    System.out.println("Duplicate booking blocked.");
                }
                break;
            }
        }
        Flight sameFlight = service.search(from, to, tomorrow).get(0);
        check(sameFlight.countFreeSeats() == freeBefore - 1, "Booking lost after searching");
        System.out.println("Booking checks passed.");
    }

    private static void checkOrder(List<Flight> flights) {
        for (int i = 1; i < flights.size(); i++) {
            Flight previous = flights.get(i - 1);
            Flight current = flights.get(i);
            check(previous.getPrice() <= current.getPrice(), "Prices out of order");
            if (previous.getPrice() == current.getPrice()) {
                check(previous.getDeparture().isBefore(current.getDeparture()), "Wrong tie order");
            }
        }
    }

    private static void check(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
