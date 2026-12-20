package com.airlineresrvation.ui;

import com.airlineresrvation.models.Flight;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Small pieces of the layout shared by more than one page.
public class Ui {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH);

    public static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    public static Button button(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        return button;
    }

    public static HBox heading(String title, Button back) {
        HBox row = new HBox(label(title, "page-title"), space(), back);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public static Label errorLabel() {
        Label error = label("", "error");
        error.setWrapText(true);
        error.setVisible(false);
        // A hidden error should take up no space.
        error.managedProperty().bind(error.visibleProperty());
        return error;
    }

    public static Region space() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    public static SVGPath plane() {
        SVGPath plane = new SVGPath();
        plane.setContent("M0 5 L4 5 L9 10 L16 10 L10 0 L14 0 L25 10 L32 10 "
                + "Q41 13 32 16 L25 16 L14 26 L10 26 L16 16 L9 16 L4 21 L0 21 L3 13 Z");
        plane.getStyleClass().add("plane");
        return plane;
    }

    public static HBox logo() {
        SVGPath icon = plane();
        icon.setRotate(-25);
        HBox logo = new HBox(9, icon, label("Skyway", "brand"));
        logo.setAlignment(Pos.CENTER_LEFT);
        return logo;
    }

    public static StackPane header() {
        SVGPath guest = new SVGPath();
        guest.setContent("M5 5 A4 4 0 1 0 13 5 A4 4 0 1 0 5 5 M1 19 Q1 12 9 12 Q17 12 17 19");
        guest.getStyleClass().add("guest");
        HBox bar = new HBox(10, logo(), space(), guest, label("Guest booking", "muted"));
        bar.setMaxWidth(960);
        bar.setAlignment(Pos.CENTER_LEFT);
        StackPane header = new StackPane(bar);
        header.getStyleClass().add("header");
        return header;
    }

    public static VBox detail(String title, String value) {
        return new VBox(5, label(title, "muted"), label(value, "value"));
    }

    public static String route(Flight flight) {
        return flight.getFrom().getName() + "  →  " + flight.getTo().getName();
    }

    public static String when(LocalDateTime dateTime) {
        return dateTime.format(DATE) + "  ·  " + dateTime.toLocalTime();
    }

    public static VBox summary(Flight flight) {
        VBox box = new VBox(10, label("Flight " + flight.getNumber(), "muted"),
                label(route(flight), "card-title"), label(when(flight.getDeparture()), "body"));
        box.getStyleClass().add("summary");
        return box;
    }
}
