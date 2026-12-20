package com.airlineresrvation.ui;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.models.Ticket;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

public final class TicketPage extends VBox {
    private final Label message = Ui.label("", "muted");

    public TicketPage(Main app, Ticket ticket) {
        setAlignment(Pos.TOP_CENTER);
        setSpacing(20);
        VBox card = ticketCard(ticket);

        Button download = Ui.button("Download PDF", "primary");
        download.setOnAction(event -> downloadTicket(app, card, ticket));
        Button home = Ui.button("Back to home", "secondary");
        home.setOnAction(event -> app.showHome());
        HBox actions = new HBox(14, download, home);
        actions.setAlignment(Pos.CENTER);

        message.setMaxWidth(730);
        message.setWrapText(true);
        getChildren().addAll(Ui.label("Booking confirmed", "page-title"),
                Ui.label("Your demo payment was successful. Save your ticket before leaving this page.", "muted"),
                card, actions, message);
    }

    private VBox ticketCard(Ticket ticket) {
        Flight flight = ticket.getFlight();
        HBox heading = new HBox(Ui.logo(), Ui.space(), Ui.detail("Booking reference", ticket.getReference()));
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox from = new VBox(3, Ui.label(flight.getFrom().getCode(), "page-title"),
                Ui.label(flight.getFrom().getName(), "body"));
        VBox to = new VBox(3, Ui.label(flight.getTo().getCode(), "page-title"),
                Ui.label(flight.getTo().getName(), "body"));
        to.setAlignment(Pos.CENTER_RIGHT);
        HBox route = new HBox(from, Ui.space(), Ui.plane(), Ui.space(), to);
        route.setAlignment(Pos.CENTER_LEFT);

        HBox details = new HBox(Ui.detail("Flight", flight.getNumber()), Ui.space(),
                Ui.detail("Departure", Ui.when(flight.getDeparture())), Ui.space(),
                Ui.detail("Arrival", Ui.when(flight.getArrival())), Ui.space(),
                Ui.detail("Seat", ticket.getSeat().getNumber()), Ui.space(),
                Ui.detail("Paid (USD)", "$" + flight.getPrice()));
        Label passenger = Ui.label(ticket.getPassenger(), "value");
        passenger.setWrapText(true);
        VBox name = new VBox(5, Ui.label("Passenger", "muted"), passenger);
        VBox card = new VBox(18, heading, new Separator(), route, name, details,
                new Separator(), Ui.label("Demo ticket only   ·   Times shown in your local time zone   ·   Not valid for travel", "muted"));
        card.getStyleClass().add("ticket");
        card.setMaxWidth(730);
        return card;
    }

    private void downloadTicket(Main app, VBox card, Ticket ticket) {
        FileChooser dialog = new FileChooser();
        dialog.setTitle("Save your ticket");
        dialog.setInitialFileName("Skyway-" + ticket.getReference() + ".pdf");
        dialog.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF document", "*.pdf"));
        File file = dialog.showSaveDialog(getScene().getWindow());
        if (file == null) return;
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
            if (file.exists()) {
                message.setText("That PDF already exists. Choose a new filename or select the existing PDF.");
                return;
            }
        }

        // Double the resolution for a clearer PDF, and capture only the ticket.
        SnapshotParameters settings = new SnapshotParameters();
        settings.setTransform(new Scale(2, 2));
        WritableImage image = card.snapshot(settings, null);
        try {
            app.getService().savePdf(image, file);
            message.setText("Ticket saved to " + file.getAbsolutePath());
        } catch (IOException problem) {
            message.setText("Could not save the PDF. Choose another folder and try again.");
        }
    }
}
