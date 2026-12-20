package com.airlineresrvation;

import com.airlineresrvation.models.*;
import com.airlineresrvation.service.AirlineService;
import java.time.LocalDate;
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
        int lowestPrice = service.price(from, to, 0);
        boolean foundOffer = false;
        for (Flight flight : flights) {
            check(flight.getSeats().size() == 60, "Incorrect seat count");
            check(flight.getPrice() >= lowestPrice, "Fare below minimum");
            if (flight.getPrice() == lowestPrice) foundOffer = true;
        }
        check(foundOffer, "The advertised fare is missing");

        Flight first = flights.get(0);
        int freeBefore = first.countFreeSeats();
        for (Seat seat : first.getSeats()) {
            if (!seat.isTaken()) {
                Ticket ticket = service.pay(first, seat, "Test Passenger");
                check(ticket.getSeat() == seat, "Incorrect seat on ticket");
                check(seat.isTaken(), "Seat is still available");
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

    private static void check(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
