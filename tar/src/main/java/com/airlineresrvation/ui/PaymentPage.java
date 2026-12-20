package com.airlineresrvation.ui;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.models.Seat;
import com.airlineresrvation.models.Ticket;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class PaymentPage extends VBox {
    public PaymentPage(Main app, SeatsPage seats, Flight flight, Seat seat) {
        setSpacing(24);
        Button back = Ui.button("←  Change seat", "secondary");
        back.setOnAction(event -> app.showPage(seats));
        HBox heading = Ui.heading("Payment", back);

        TextField name = new TextField();
        name.setPromptText("Full name as it should appear on the ticket");
        Label error = Ui.errorLabel();

        VBox card = new VBox(7, Ui.label("Demo card   ••••   4242", "value"),
                Ui.label("Simulated payment. No money will be charged.", "muted"));
        card.getStyleClass().add("demo-card");

        Button pay = Ui.button("Pay $" + flight.getPrice() + " with demo card", "primary");
        pay.setMaxWidth(Double.MAX_VALUE);
        pay.setDefaultButton(true);
        pay.setOnAction(event -> {
            try {
                Ticket ticket = app.getService().pay(flight, seat, name.getText());
                app.showPage(new TicketPage(app, ticket));
            } catch (IllegalArgumentException problem) {
                error.setText(problem.getMessage());
                error.setVisible(true);
            }
        });

        VBox form = new VBox(17, Ui.label("Passenger name", "card-title"), name,
                Ui.label("Payment method", "field-label"), card, error, pay);
        form.getStyleClass().add("summary");
        form.setPrefWidth(510);
        getChildren().addAll(heading, new HBox(30, form, bookingDetails(flight, seat)));
    }

    private VBox bookingDetails(Flight flight, Seat seat) {
        VBox details = Ui.summary(flight);
        details.setPrefWidth(420);
        details.setMaxHeight(USE_PREF_SIZE);
        details.getChildren().addAll(new Separator(),
                new HBox(Ui.label("Seat", "muted"), Ui.space(), Ui.label(seat.getNumber(), "value")),
                new HBox(Ui.label("Passenger", "muted"), Ui.space(), Ui.label("1 adult", "body")),
                new Separator(), new HBox(Ui.label("Total (USD)", "value"), Ui.space(),
                        Ui.label("$" + flight.getPrice(), "price")));

        return details;
    }
}
