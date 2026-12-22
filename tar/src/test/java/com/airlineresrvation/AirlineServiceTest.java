package com.airlineresrvation;

import com.airlineresrvation.models.*;
import com.airlineresrvation.service.AirlineService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AirlineServiceTest {
    private AirlineService service;
    private City cairo;
    private City istanbul;
    private LocalDate tomorrow;
    private Flight flight;
    private Seat seat;

    @BeforeEach
    void setUp() throws IOException {
        service = new AirlineService();
        cairo = service.findCity("CAI");
        istanbul = service.findCity("IST");
        tomorrow = LocalDate.now().plusDays(1);

        // Use one free seat so payment tests never depend on random seats.
        seat = new Seat("1A", false);
        flight = new DiscountedFlight("SW102", cairo, istanbul,
                tomorrow.atTime(9, 30), 125, 119, List.of(seat), 101);
    }

    @Test
    @DisplayName("TC01 - A seat cannot be sold twice")
    void rejectDoubleBooking() {
        service.pay(flight, seat, "Omar");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.pay(flight, seat, "Sara"));

        assertEquals("Please choose an available seat on this flight.", error.getMessage());
        assertTrue(seat.isTaken(), "The first booking must stay in place");
    }

    @Test
    @DisplayName("TC02 - Payment issues the correct ticket and reserves the seat")
    void issueTicket() {
        Ticket ticket = service.pay(flight, seat, "  Omar  ");

        assertAll("Ticket and seat",
                () -> assertEquals("Omar", ticket.getPassenger()),
                () -> assertSame(flight, ticket.getFlight()),
                () -> assertSame(seat, ticket.getSeat()),
                () -> assertEquals(101, ticket.getFlight().getPrice()),
                () -> assertEquals(0, flight.countFreeSeats()),
                () -> assertTrue(seat.isTaken()));
    }

    @Test
    @DisplayName("TC03 - A blank name leaves the seat available")
    void rejectBlankName() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.pay(flight, seat, "   "));

        assertEquals("Enter a passenger name of 1 to 40 characters.", error.getMessage());
        assertTrue(seat.isAvailable(), "Invalid input must not reserve the seat");
    }

    @RepeatedTest(5)
    @DisplayName("TC04 - Search sorts flights by price and then departure time")
    void sortFlights() {
        List<Flight> flights = service.search(cairo, istanbul, tomorrow);

        assertEquals(10, flights.size(), "Tomorrow should have ten flights");
        assertEquals(101, flights.get(0).getPrice(), "The cheapest fare should come first");

        for (int i = 1; i < flights.size(); i++) {
            Flight previous = flights.get(i - 1);
            Flight current = flights.get(i);
            assertTrue(previous.getPrice() <= current.getPrice(), "Prices are out of order");

            if (previous.getPrice() == current.getPrice()) {
                assertTrue(previous.getDeparture().isBefore(current.getDeparture()),
                        "For equal prices, the earlier flight should come first");
            }
        }
    }
}
