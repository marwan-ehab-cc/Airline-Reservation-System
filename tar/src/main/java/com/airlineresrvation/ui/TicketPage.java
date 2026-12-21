package com.airlineresrvation.ui;

import com.airlineresrvation.Main;
import com.airlineresrvation.models.Flight;
import com.airlineresrvation.models.Ticket;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class TicketPage extends VBox {
    private final Label message = Ui.label("", "muted");

    public TicketPage(Main app, Ticket ticket) {
        setAlignment(Pos.TOP_CENTER);
        setSpacing(20);
        VBox card = ticketCard(ticket);

        Button print = Ui.button("Print / Save PDF", "primary");
        print.setOnAction(event -> printTicket(card));
        Button home = Ui.button("Back to home", "secondary");
        home.setOnAction(event -> app.showHome());
        HBox actions = new HBox(14, print, home);
        actions.setAlignment(Pos.CENTER);

        message.setMaxWidth(730);
        message.setWrapText(true);
        getChildren().addAll(Ui.label("Booking confirmed", "page-title"),
                Ui.label("To save a PDF on Windows, choose Microsoft Print to PDF in the print dialog.", "muted"),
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

    private void printTicket(VBox card) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            message.setText("No printer found. On Windows, enable Microsoft Print to PDF and try again.");
            return;
        }
        if (!job.showPrintDialog(getScene().getWindow())) {
            message.setText("Printing canceled. You can try again.");
            return;
        }

        // Fit a copy of the ticket on one page without changing the screen.
        PageLayout page = job.getJobSettings().getPageLayout();
        ImageView copy = new ImageView(card.snapshot(null, null));
        copy.setPreserveRatio(true);
        copy.setFitWidth(page.getPrintableWidth());
        copy.setFitHeight(page.getPrintableHeight());

        if (job.printPage(copy) && job.endJob()) {
            message.setText("Ticket sent to the selected printer.");
        } else {
            job.cancelJob();
            message.setText("Could not print. Check your printer and try again.");
        }
    }
}
