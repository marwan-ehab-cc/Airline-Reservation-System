# Skyway airline reservation

A JavaFX desktop project for booking a one-way flight as a guest. All flights, prices, payments and tickets are simulated. The app uses Java and JavaFX, with a local CSV for cities and JavaFX CSS for colors and spacing.

## Start here

Use JDK 21. Extract the whole ZIP before running anything. The first run needs internet access so Maven can download JavaFX and the build tools. You can leave your JavaFX module path and VM options blank.

- **Windows** — Double-click `Run-Windows.bat` next to this guide.
- **NetBeans** — Choose **File → Open Project**, select the inner `tar` folder that contains `pom.xml`, then press **F6** to run the project. The included `nbactions.xml` runs the JavaFX Maven goal.
- **VS Code or a terminal** — Open the `tar` folder. In Windows PowerShell, run `.\mvnw.cmd javafx:run`. On Linux or macOS, run `sh mvnw javafx:run`. If Maven is already installed, `mvn javafx:run` works too.

If you see a missing JavaFX class such as `Stage`, use **Run Project** or the Maven command above. Running a single Java file can skip the JavaFX libraries. If Java cannot be found, check `java -version` and `javac -version` and select the JDK in your IDE.

## Run the JUnit 5 tests

Open the inner `tar` directory with `pom.xml`. Use JDK 21. Maven downloads the dependencies on the first run.

- **Windows** — Open CMD or PowerShell in that folder and enter `.\mvnw.cmd test`.
- **Linux or macOS** — Run `sh mvnw test`.
- **NetBeans** — Open the `tar` project and choose **Run > Test Project**.
- **Only the double booking case on Windows** — Run `.\mvnw.cmd test "-Dtest=AirlineServiceTest#rejectDoubleBooking"`.

The test class is `tar/src/test/java/com/airlineresrvation/AirlineServiceTest.java`. The tests call the service directly. No JavaFX window opens and no card information is needed. The production classes are unchanged.

| Case | Input | Expected result |
| --- | --- | --- |
| TC01 | Omar pays for 1A, then Sara tries to buy the same seat on SW102. | The second call throws IllegalArgumentException with the seat warning. The seat remains taken. |
| TC02 | A name with spaces around Omar and an available seat. | The ticket contains Omar, the chosen flight and seat, and a fare of $101. The one test seat is taken. |
| TC03 | Three spaces as the name. | The service reports an invalid name and leaves seat 1A free. |
| TC04 | Five searches on fresh schedules from Cairo to Istanbul for tomorrow. | Each returns ten flights, cheapest first at $101. Earlier departures win price ties. |

The first three cases use a small test flight with one seat. The fourth uses the actual schedule generator. The expected total is eight executions, because the fourth case runs five times.

### Reading the test

- `@BeforeEach` prepares fresh data for every run, including each repetition.
- `@Test` marks a test method. `@DisplayName` describes the rule being checked.
- `assertThrows` checks that the operation rejects invalid input. The arrow in `() -> service.pay(...)` lets JUnit run the call and catch the exception.
- `assertEquals` compares the expected value with the actual one. `assertTrue` checks a condition.
- `assertAll` reports all failed ticket checks together. `assertSame` verifies that the ticket points to the exact flight and seat objects.
- `@RepeatedTest(5)` runs the sorting case five times because departure times and prices vary.

## Try one booking

1. Choose two cities and a date, or click an offer. Each offer starts in Cairo and uses the displayed date.
2. Flights appear cheapest first. Scroll through the list and select one. Times use your computer's local clock. A date in the past or a route to the same city shows a warning.
3. Choose a gray seat. Red seats are taken. Your choice turns yellow. Click **Confirm seat** to turn it green. You can still change it before paying.
4. Click **Continue to payment**. Enter a passenger name and use the demo card. There is no registration or real payment.
5. Click **Print / Save PDF**. On Windows select **Microsoft Print to PDF**, click **Print**, choose a filename and save. Check the file before clicking **Back to home**.
6. Search for the same route and date while the app is open. The paid seat on that flight is now red. Closing the app clears the schedule and bookings. PDF files you saved stay on your computer.

## Chapter 13 requirements

| Requirement | Where to look | How it works |
| --- | --- | --- |
| Inheritance | `models/DiscountedFlight.java` | A discounted flight extends the concrete class `Flight`. The call to `super(...)` sets up its route, seats, times and regular price. |
| Polymorphism | `models/Flight.java` and `ui/FlightsPage.java` | Every row uses `flight.getPrice()` and `flight.getFareLabel()`. A regular flight shows its full price and “Standard”. A discounted flight overrides both methods to show the offer price and savings. |
| Interface | `models/Bookable.java` | Both `Seat` and `Flight` implement `isAvailable()`. A seat must be free. A flight must leave in the future and have a free seat. |
| Generic sorting | `service/AirlineService.java` | At the end of `search()`, Java's generic `Collections.sort(available)` orders the flights. `Flight` implements `Comparable<Flight>`. Its `compareTo()` compares the price passengers pay, then the departure time for equal prices. |

**Try it.** Search Cairo to Istanbul for tomorrow. Look for “Save $…” next to the flight number. The cheapest fare is $101. Swap the cities and search again to see “Standard”. In both lists, an earlier flight comes first when two tickets have the same price.

**Example from the test.** A $120 flight on sale for $102 appears before a standard $110 flight. Both objects are stored as `Flight`. Java calls the correct version of `getPrice()` for each object.

## Read the code in this order

Start with `Main.showHome()`. On the home page, the search button calls `searchFlights()`, which asks `AirlineService.search()` for matching flights. Follow the button actions to the next page. On the last page, follow the Print button to the short `printTicket` method in `TicketPage.java`.

The Java folders below are relative to `tar/src/main/java/com/airlineresrvation`. The resources folder is under `tar/src/main`.

| File or folder | What it does |
| --- | --- |
| `Main.java` | Starts one window and changes the page inside it. |
| `models/City.java` | Stores a city name, airport code and two coordinates. |
| `models/Seat.java` | Stores the seat number and whether it is taken. |
| `models/Flight.java` | Holds the route, departure, duration, price and seats. Compares flights for sorting. |
| `models/DiscountedFlight.java` | Inherits the common flight details and shows the offer price and savings. |
| `models/Bookable.java` | Declares the availability check shared by flights and seats. |
| `models/Ticket.java` | Connects one passenger to one flight and seat. |
| `service/AirlineService.java` | Reads cities, calculates fares, generates flights and seats, handles demo payment and creates tickets. This is the only service file. |
| `ui/HomePageFrontend.java` | Shows the search form, swap button and three offers. |
| `ui/FlightsPage.java`, `SeatsPage.java`, `PaymentPage.java`, `TicketPage.java` | Each class builds one step of the booking. |
| `ui/Ui.java` | Makes the small controls and labels used on several pages. |
| `resources/cities.csv` | Holds 48 cities with horizontal and vertical map coordinates in kilometers. |
| `resources/style.css` | Sets colors, spacing and text styles. |
| `resources/images/` | Contains the four PNG files for the home page. |

The folders `models`, `service` and `ui` sit next to `Main.java`. Maven builds the `target` folder automatically. The wrapper scripts install Maven and are separate from the application code.

## Common changes

- **Prices** — Edit `BASE_FARE` and `PRICE_PER_KM` at the top of `AirlineService.java`. The `discount()` method holds the three offer percentages.
- **Seats** — Edit `ROWS` and `LAYOUT` in `Seat.java`. Each letter represents a seat and the space represents the aisle. The screen and service read the same layout.
- **Offer colors** — Edit `.offer:hover` and `.offer:focused` in `style.css`. Keep the shadow and size fixed so the page stays still when moving between offers.

## Change the home page images

Open `tar/src/main/resources/images/`. Replace any PNG with a new image of the same name, then rebuild and run the project. Each picture loads directly from its own file. You can change one without editing any Java code.

| File | Used for | Original dimensions |
| --- | --- | --- |
| `banner.png` | Airplane background | 1536 × 484 |
| `istanbul.png` | Istanbul offer | 510 × 334 |
| `paris.png` | Paris offer | 510 × 334 |
| `dubai.png` | Dubai offer | 510 × 334 |

## Coordinates in kilometers

Use the matching `cities.csv` and `AirlineService.java` together. The CSV header is `name,code,x_km,y_km`. The coordinates are already in kilometers, so the application does no angle conversion.

Cairo is at (0, 0). X increases to the right and Y increases upward on the map. Negative numbers are valid. For example, Istanbul is at (−191.617, 1219.696). The straight line from Cairo to Istanbul measures about 1,235 km on this map.

The coordinates use an azimuthal equidistant map centered on Cairo with a sphere radius of 6,371 km. This preserves distances from Cairo to each listed city to the nearest kilometer. Other routes are flat-map estimates and may be substantially longer than the real surface distance, especially far from Cairo. The app uses these estimates for both prices and flight times.

## How the price works

1. `distanceKm` subtracts the X coordinates to get `dx` and the Y coordinates to get `dy`. It calculates `sqrt(dx * dx + dy * dy)` and rounds once to the nearest kilometer.
2. Start with $45 and add $0.06 per kilometer. The departure time can add $0 to $45 in $5 steps.
3. Apply any route discount, then round to a whole dollar. The price on each offer uses a zero surcharge. At least two time slots per full day use that rate.

For a 1,000 km example with a $10 surcharge, the price is $45 + $60 + $10 = $115 before any discount. A 20% discount makes it $92. All amounts are in USD.

The service generates ten departures on a full day. Today's search skips departures that have already passed. Each plane has 10 rows of 6 seats, with a random selection taken at the beginning. The service keeps the generated flights in memory by route and date.

## Print or save the ticket

The print button asks JavaFX for a PrinterJob. You pick a printer. Skyway fits a copy of just the ticket card inside the printable area, keeping its proportions. The selected printer handles the output.

- **Save on Windows.** Choose **Microsoft Print to PDF**, then **Print**. Choose a folder and save with a name such as Skyway-Ticket.pdf. A normal paper printer will print on paper.
- **Other systems.** Choose a PDF printer or the system's save-as-PDF option if available. The project includes no PDF library.
- **No printer listed.** Enable a PDF printer or install a printer on the computer, then try again.
- **Cancel or retry.** Your paid seat stays booked. You can print again without repeating payment while you are on the ticket page.

## Optional manual check

Run `BookingCheck.java` under **Test Packages** as a Java main class. It checks both flight types, sorting, the distance formula, offer, seat count, payment, repeat search and duplicate booking prevention. It prints **Booking checks passed** on success.

To check the home page, move the pointer across Istanbul, Paris and Dubai, then press Tab to focus each offer. Only the card color should change. Repeat with a shorter window that needs a scrollbar. Click each offer and use **Edit search** to return.

## City data

The city list includes popular international destinations from [Euromonitor's 2025 destination overview](https://www.euromonitor.com/newsroom/press-releases/euromonitor-international-unveils-worlds-top-100-city-destinations-for-2025), Egyptian cities and other major hubs. The CSV is alphabetical. The map positions were calculated from approximate city centers. See [GeoNames](https://www.geonames.org/) for geographic reference. The airport codes identify one example airport per city. Every route is available for this classroom simulation, even if a real nonstop flight does not exist.
