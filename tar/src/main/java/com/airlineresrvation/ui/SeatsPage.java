package com.airlineresrvation.ui;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.models.Seat;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;

public final class SeatsPage extends VBox {
    private final Main app;
    private final Flight flight;
    private final Label choice = Ui.label("No seat selected", "value");
    private final Button next = Ui.button("Confirm seat", "primary");
    private Seat selected;
    private Button selectedButton;
    private boolean confirmed;

    public SeatsPage(Main app, FlightsPage flights, Flight flight) {
        this.app = app;
        this.flight = flight;
        setSpacing(20);
        Button back = Ui.button("←  All flights", "secondary");
        back.setOnAction(event -> app.showPage(flights));
        HBox heading = Ui.heading("Choose your seat", back);

        next.setDisable(true);
        next.setMaxWidth(Double.MAX_VALUE);
        next.setOnAction(event -> confirmOrContinue());

        VBox map = new VBox(15, cabin(), legend());
        map.setAlignment(Pos.TOP_CENTER);
        HBox content = new HBox(54, map, seatSummary());
        content.setAlignment(Pos.TOP_CENTER);
        getChildren().addAll(heading, content);
    }

    private VBox seatSummary() {
        VBox details = Ui.summary(flight);
        details.setSpacing(15);
        HBox fare = new HBox(Ui.label("Ticket price", "muted"), Ui.space(),
                Ui.label("$" + flight.getPrice(), "price"));
        fare.setAlignment(Pos.CENTER_LEFT);
        details.getChildren().addAll(new Separator(), fare, new Separator(), choice,
                Ui.label("Click any available seat to change your choice.", "muted"), next);
        details.setMaxHeight(USE_PREF_SIZE);
        details.setPrefWidth(396);

        return details;
    }

    private Label gridLabel(String text) {
        Label label = Ui.label(text, "muted");
        label.setPrefWidth(38);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private VBox cabin() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(6);
        for (int col = 0; col < Seat.LAYOUT.length(); col++) {
            String letter = String.valueOf(Seat.LAYOUT.charAt(col));
            grid.add(gridLabel(letter), col, 0);
        }

        int index = 0;
        for (int row = 1; row <= Seat.ROWS; row++) {
            for (int col = 0; col < Seat.LAYOUT.length(); col++) {
                if (Seat.LAYOUT.charAt(col) == ' ') {
                    grid.add(gridLabel(String.valueOf(row)), col, row);
                } else {
                    Seat seat = flight.getSeats().get(index);
                    grid.add(seatButton(seat), col, row);
                    index++;
                }
            }
        }
        VBox plane = new VBox(9, Ui.label("Front of plane", "field-label"), grid);
        plane.setAlignment(Pos.CENTER);
        plane.getStyleClass().add("cabin");
        return plane;
    }

    private Button seatButton(Seat seat) {
        // The back, armrests and cushion of one chair.
        SVGPath chair = new SVGPath();
        chair.getStyleClass().add("chair");
        chair.setContent("M5 17 V5 Q5 1 9 1 H21 Q25 1 25 5 V17 Z "
                + "M1 14 H4 V19 H26 V14 H29 V24 Q29 27 26 27 H4 Q1 27 1 24 Z");
        Button button = Ui.button("", "seat");
        button.setGraphic(chair);
        button.setAccessibleText("Seat " + seat.getNumber());
        button.setTooltip(new Tooltip(seat.getNumber()));
        if (seat.isTaken()) {
            button.getStyleClass().add("taken");
            button.setDisable(true);
        } else {
            button.setOnAction(event -> selectSeat(seat, button));
        }
        return button;
    }

    private void selectSeat(Seat seat, Button button) {
        if (selectedButton != null) {
            selectedButton.getStyleClass().removeAll("choosing", "confirmed");
        }
        selected = seat;
        selectedButton = button;
        confirmed = false;
        button.getStyleClass().add("choosing");
        choice.setText("Selected seat  " + seat.getNumber());
        next.setText("Confirm seat");
        next.setDisable(false);
    }

    private void confirmOrContinue() {
        if (confirmed) {
            app.showPage(new PaymentPage(app, this, flight, selected));
        } else {
            confirmed = true;
            selectedButton.getStyleClass().remove("choosing");
            selectedButton.getStyleClass().add("confirmed");
            choice.setText("Confirmed seat  " + selected.getNumber());
            next.setText("Continue to payment");
        }
    }

    private HBox legend() {
        HBox colors = new HBox(15, key("Available", "empty"), key("Taken", "taken"),
                key("Selected", "choosing"), key("Confirmed", "confirmed"));
        colors.setAlignment(Pos.CENTER);
        return colors;
    }

    private HBox key(String name, String color) {
        Region square = new Region();
        square.setPrefSize(12, 12);
        square.setMaxHeight(12);
        square.getStyleClass().addAll("key", color);
        HBox item = new HBox(5, square, Ui.label(name, "muted"));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }
}
