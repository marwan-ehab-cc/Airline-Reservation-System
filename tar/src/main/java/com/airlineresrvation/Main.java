package com.airlineresrvation;

import java.io.IOException;

import com.airlineresrvation.service.AirlineService;
import com.airlineresrvation.ui.HomePageFrontend;
import com.airlineresrvation.ui.Ui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int PAGE_WIDTH = 960;
    private AirlineService service;
    private final ScrollPane scroll = new ScrollPane();
    private final Group content = new Group();
    private final Scale zoom = new Scale();

    @Override
    public void start(Stage window) {
        try {
            service = new AirlineService();
        } catch (IOException error) {
            new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
            return;
        }

        setupScrolling();
        BorderPane layout = new BorderPane();
        layout.setTop(Ui.header());
        layout.setCenter(scroll);

        Scene scene = new Scene(layout, 1100, 780);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        window.setTitle("Skyway | Airline reservation");
        window.setScene(scene);
        window.setMinWidth(820);
        window.setMinHeight(560);
        showHome();
        window.show();
    }

    private void setupScrolling() {
        StackPane center = new StackPane(content);
        center.setAlignment(Pos.TOP_CENTER);
        center.setMinWidth(0);
        center.getStyleClass().add("page");
        scroll.setContent(center);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        // Shrink the page on small screens, leaving space for margins and scrolling.
        scroll.widthProperty().addListener((property, oldWidth, width) -> {
            double room = width.doubleValue() - 60;
            double factor = Math.min(1, room / PAGE_WIDTH);
            zoom.setX(factor);
            zoom.setY(factor);
        });
    }

    public AirlineService getService() {
        return service;
    }

    // Only the content changes. The same window and service stay open.
    public void showPage(VBox page) {
        page.setPrefWidth(PAGE_WIDTH);
        page.getTransforms().setAll(zoom);
        content.getChildren().setAll(page);
        scroll.setVvalue(0);
    }

    public void showHome() {
        showPage(new HomePageFrontend(this));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
//cd tar
//.\mvnw.cmd clean javafx:run