package com.airlineresrvation.ui;

import java.time.LocalDate;
import java.util.List;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.City;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.service.AirlineService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.converter.LocalDateStringConverter;

public final class HomePageFrontend extends VBox {
    private final Main app;
    private final AirlineService service;
    private final ComboBox<City> from = new ComboBox<>();
    private final ComboBox<City> to = new ComboBox<>();
    private final DatePicker date = new DatePicker(LocalDate.now().plusDays(1));
    private final Label error = Ui.errorLabel();

    public HomePageFrontend(Main app) {
        this.app = app;
        service = app.getService();
        setAlignment(Pos.TOP_CENTER);

        HBox search = searchBox();
        VBox.setMargin(search, new Insets(-53, 22, 0, 22));
        VBox.setMargin(error, new Insets(12, 0, 0, 0));

        HBox heading = new HBox(Ui.label("Special offers", "section-title"),
                Ui.space(), Ui.label("One-way flights from Cairo", "muted"));
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(heading, new Insets(24, 0, 12, 0));

        HBox offers = new HBox(18,
                offer("IST", "Türkiye", "istanbul.png"),
                offer("CDG", "France", "paris.png"),
                offer("DXB", "United Arab Emirates", "dubai.png"));
        getChildren().addAll(banner(), search, error, heading, offers);
    }

    private ImageView picture(String fileName, int width, int height) {
        ImageView image = new ImageView("/images/" + fileName);
        image.setFitWidth(width);
        image.setFitHeight(height);

        // Round the corners of the displayed picture.
        Rectangle corners = new Rectangle(width, height);
        corners.setArcWidth(26);
        corners.setArcHeight(26);
        image.setClip(corners);
        return image;
    }

    private StackPane banner() {
        ImageView sky = picture("banner.png", 960, 288);
        VBox title = new VBox(8, Ui.label("Where to next?", "hero-title"),
                Ui.label("Find a one-way flight and choose your seat.", "subtitle"));
        title.setPadding(new Insets(70, 0, 0, 38));
        return new StackPane(sky, title);
    }

    private HBox searchBox() {
        from.getItems().addAll(service.getCities());
        to.getItems().addAll(service.getCities());
        from.setValue(service.findCity("CAI"));
        to.setValue(service.findCity("CDG"));
        from.setPrefWidth(221);
        to.setPrefWidth(221);
        date.setPrefWidth(185);
        date.setEditable(false);
        date.setConverter(new LocalDateStringConverter(Ui.DATE, null));

        Button swap = Ui.button("⇄", "swap");
        
        swap.setOnAction(event -> swapCities());

        Button search = Ui.button("Search flights", "primary");
        search.setPrefWidth(156);
        search.setOnAction(event -> searchFlights());
        VBox origin = new VBox(7, Ui.label("From", "field-label"), from);
        VBox destination = new VBox(7, Ui.label("To", "field-label"), to);
        VBox departure = new VBox(7, Ui.label("Departure", "field-label"), date);
        HBox fields = new HBox(12, origin, swap, destination, departure, search);
        fields.setAlignment(Pos.BOTTOM_CENTER);
        fields.getStyleClass().add("search-box");
        return fields;
    }

    private void swapCities() {
        City oldFrom = from.getValue();
        from.setValue(to.getValue());
        to.setValue(oldFrom);
    }

    private Button offer(String code, String country, String fileName) {
        City cairo = service.findCity("CAI");
        City destination = service.findCity(code);
        int saving = service.discount(cairo, destination);
        int price = service.price(cairo, destination, 0);

        ImageView image = picture(fileName, 308, 156);
        Label badge = Ui.label(saving + "% off", "offer-badge");
        StackPane.setMargin(badge, new Insets(12));
        StackPane top = new StackPane(image, badge);
        top.setAlignment(Pos.TOP_LEFT);

        VBox city = new VBox(3, Ui.label(destination.getName(), "card-title"), Ui.label(country, "muted"));
        HBox info = new HBox(6, city, Ui.space(), Ui.label("From", "muted"), Ui.label("$" + price, "price"));
        info.setAlignment(Pos.CENTER_LEFT);
        info.setPadding(new Insets(12, 14, 15, 14));
        Button button = Ui.button("", "offer");
        button.setGraphic(new VBox(top, info));
        button.setAccessibleText("Cairo to " + destination.getName() + " from $" + price);
        button.setOnAction(event -> {
            from.setValue(cairo);
            to.setValue(destination);
            searchFlights();
        });
        return button;
    }

    private void searchFlights() {
        try {
            List<Flight> flights = service.search(from.getValue(), to.getValue(), date.getValue());
            if (flights.isEmpty()) {
                showError("No flights left on this date. Please choose a later day.");
                return;
            }
            error.setVisible(false);
            app.showPage(new FlightsPage(app, this, flights));
        } catch (IllegalArgumentException problem) {
            showError(problem.getMessage());
        }
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisible(true);
    }
}
