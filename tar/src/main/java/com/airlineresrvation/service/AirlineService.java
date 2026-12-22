package com.airlineresrvation.service;

import com.airlineresrvation.models.City;
import com.airlineresrvation.models.DiscountedFlight;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.models.Seat;
import com.airlineresrvation.models.Ticket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class AirlineService {
    private static final int BASE_FARE = 45;
    private static final double PRICE_PER_KM = 0.06;
    private static final int SPEED_KMH = 800;

    private final List<City> cities = new ArrayList<>();
    private final HashMap<String, List<Flight>> schedule = new HashMap<>();
    private final Random random = new Random();
    private int nextFlight = 100;
    private int nextTicket = 100000 + random.nextInt(800000);

    public AirlineService() throws IOException {
        InputStream file = getClass().getResourceAsStream("/cities.csv");
        if (file == null) {
            throw new IOException("Could not find cities.csv in the resources folder.");
        }

        InputStreamReader text = new InputStreamReader(file, StandardCharsets.UTF_8);
        try (BufferedReader reader = new BufferedReader(text)) {
            String header = reader.readLine();
            if (!"name,code,x_km,y_km".equals(header)) {
                throw new IOException("Use the cities.csv file with x_km and y_km columns.");
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] data = line.split(",", -1);
                if (data.length != 4 || data[0].isBlank() || data[1].isBlank()) {
                    throw new IOException("Check the city name, code and coordinates in this row: " + line);
                }
                double x = Double.parseDouble(data[2]);
                double y = Double.parseDouble(data[3]);
                cities.add(new City(data[0].trim(), data[1].trim(), x, y));
            }
        } catch (NumberFormatException error) {
            throw new IOException("The X and Y coordinates in cities.csv must be numbers.", error);
        }
    }

    public List<City> getCities() {
        return cities;
    }

    public City findCity(String code) {
        for (City city : cities) {
            if (city.getCode().equals(code)) {
                return city;
            }
        }
        throw new IllegalArgumentException("Unknown airport code " + code);
    }

    // The CSV already stores both coordinates in kilometers.
    public int distanceKm(City from, City to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();

        // Pythagoras gives the straight-line distance on our map.
        double distance = Math.sqrt(dx * dx + dy * dy);
        return (int) Math.round(distance);
    }

    public int discount(City from, City to) {
        if (!from.getCode().equals("CAI")) return 0;
        if (to.getCode().equals("IST")) return 15;
        if (to.getCode().equals("CDG")) return 20;
        if (to.getCode().equals("DXB")) return 10;
        return 0;
    }

    // All amounts are in US dollars. Some departure times cost a little more.
    private double regularPrice(City from, City to, int extra) {
        return BASE_FARE + distanceKm(from, to) * PRICE_PER_KM + extra;
    }

    private int finalPrice(double regular, int percent) {
        double saving = regular * percent / 100;
        return (int) Math.round(regular - saving);
    }

    public int price(City from, City to, int extra) {
        return finalPrice(regularPrice(from, to, extra), discount(from, to));
    }

    public List<Flight> search(City from, City to, LocalDate date) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Choose both cities.");
        }
        if (from.getCode().equals(to.getCode())) {
            throw new IllegalArgumentException("Choose two different cities.");
        }
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Choose today or a future date.");
        }

        // A second search must show the same flights, fares and booked seats.
        String key = from.getCode() + to.getCode() + date;
        if (!schedule.containsKey(key)) {
            schedule.put(key, createFlights(from, to, date));
        }

        List<Flight> available = new ArrayList<>();
        for (Flight flight : schedule.get(key)) {
            if (flight.isAvailable()) {
                available.add(flight);
            }
        }
        // Java's generic sort uses Flight.compareTo() for each comparison.
        Collections.sort(available);
        return available;
    }

    private List<Flight> createFlights(City from, City to, LocalDate date) {
        List<Flight> flights = new ArrayList<>();
        // Add 35 minutes for takeoff and landing, then round to five minutes.
        int flyingMinutes = distanceKm(from, to) * 60 / SPEED_KMH;
        int minutes = Math.round((flyingMinutes + 35) / 5.0f) * 5;

        int percent = discount(from, to);
        // One flight per time slot, with a random minute and a random fare.
        for (int hour = 5; hour <= 23; hour += 2) {
            LocalDateTime departure = date.atTime(hour, random.nextInt(12) * 5);
            int extra = random.nextInt(10) * 5;
            if (hour == 9 || hour == 23) {
                extra = 0; // The lowest advertised fare is available every day.
            }
            String number = "SW" + nextFlight++;
            double regular = regularPrice(from, to, extra);
            int fullPrice = (int) Math.round(regular);
            List<Seat> seats = createSeats();

            if (percent > 0) {
                int offerPrice = finalPrice(regular, percent);
                flights.add(new DiscountedFlight(number, from, to, departure,
                        minutes, fullPrice, seats, offerPrice));
            } else {
                flights.add(new Flight(number, from, to, departure, minutes, fullPrice, seats));
            }
        }
        return flights;
    }

    private List<Seat> createSeats() {
        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= Seat.ROWS; row++) {
            for (char letter : Seat.LAYOUT.toCharArray()) {
                if (letter == ' ') continue;
                String number = row + String.valueOf(letter);
                boolean taken = random.nextInt(4) == 0;
                seats.add(new Seat(number, taken));
            }
        }
        return seats;
    }

    // This demo never asks for real payment details.
    public Ticket pay(Flight flight, Seat seat, String name) {
        if (name == null || name.isBlank() || name.strip().length() > 40) {
            throw new IllegalArgumentException("Enter a passenger name of 1 to 40 characters.");
        }
        if (!flight.getSeats().contains(seat) || !seat.isAvailable()) {
            throw new IllegalArgumentException("Please choose an available seat on this flight.");
        }
        if (!flight.getDeparture().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("This flight has departed. Please choose another flight.");
        }
        seat.reserve();
        return new Ticket("SW" + nextTicket++, name.strip(), flight, seat);
    }
}
