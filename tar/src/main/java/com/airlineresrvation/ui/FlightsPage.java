package com.airlineresrvation.ui;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.Flight;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import java.util.List;

public final class FlightsPage extends VBox {
    private final Main app;

    public FlightsPage(Main app, HomePageFrontend home, List<Flight> flights) {
        this.app = app;
        setSpacing(14);
        Flight first = flights.get(0);

        Button edit = Ui.button("←  Edit search", "secondary");
        edit.setOnAction(event -> app.showPage(home));
        HBox heading = Ui.heading(Ui.route(first), edit);

        String date = first.getDeparture().format(Ui.DATE);
        int discount = app.getService().discount(first.getFrom(), first.getTo());
        String count = flights.size() + " flights";
        if (flights.size() == 1) count = "1 flight";
        String details = date + "    ·    " + count + "    ·    Lowest price first    ·    Local times";
        HBox info = new HBox(Ui.label(details, "muted"), Ui.space());
        info.setAlignment(Pos.CENTER_LEFT);
        if (discount > 0) {
            info.getChildren().add(Ui.label(discount + "% discount included", "success"));
        }
        getChildren().addAll(heading, info);

        for (Flight flight : flights) {
            getChildren().add(flightRow(flight));
        }
    }

    private HBox flightRow(Flight flight) {
        SVGPath plane = Ui.plane();
        plane.setScaleX(0.75);
        plane.setScaleY(0.75);
        VBox number = Ui.detail(flight.getFareLabel(), flight.getNumber());

        String end = flight.getTo().getCode();
        long days = flight.getDaysAfterDeparture();
        if (days == 1) end += "  (+1 day)";
        if (days > 1) end += "  (+" + days + " days)";
        VBox leave = Ui.detail(flight.getFrom().getCode(), flight.getDeparture().toLocalTime().toString());
        VBox arrive = Ui.detail(end, flight.getArrival().toLocalTime().toString());
        leave.setPrefWidth(74);
        arrive.setPrefWidth(120);
        int minutes = flight.getMinutes();
        String duration = minutes / 60 + "h " + minutes % 60 + "m";
        VBox time = new VBox(4, Ui.label(duration, "muted"), Ui.label("Nonstop", "tag"));
        time.setPrefWidth(92);
        time.setAlignment(Pos.CENTER);

        VBox price = new VBox(4, Ui.label("$" + flight.getPrice(), "price"),
                Ui.label(flight.countFreeSeats() + " seats left", "muted"));
        price.setAlignment(Pos.CENTER_RIGHT);
        Button select = Ui.button("Select flight", "primary");
        select.setOnAction(event -> app.showPage(new SeatsPage(app, this, flight)));

        HBox row = new HBox(18, plane, number, Ui.space(), leave, time, arrive, Ui.space(), price, select);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("flight-row");
        return row;
    }
}
