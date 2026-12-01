package com.laundrylink.ui;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.db.config.DatabaseInitializer;
import com.laundrylink.ui.common.LoginScreen;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Application entry point. */
public class LaundryLinkApp extends Application {
    private String startupError;

    @Override public void init() {
        boolean reset = getParameters().getRaw().contains("--reset");
        try { DatabaseInitializer.initialize(reset); }
        catch (DatabaseException exception) { startupError = exception.getMessage(); }
    }

    @Override public void start(Stage stage) {
        if (startupError == null) {
            new LoginScreen(stage).show();
            return;
        }
        Label title = new Label("Laundry Link could not start");
        title.getStyleClass().add("page-title");
        Label detail = new Label(startupError);
        detail.setWrapText(true);
        VBox root = new VBox(14, title, detail);
        root.setPadding(new Insets(28));
        Scene scene = new Scene(root, 700, 240);
        var stylesheet = getClass().getResource("/styles/app.css");
        if (stylesheet != null) scene.getStylesheets().add(stylesheet.toExternalForm());
        stage.setTitle("Laundry Link - Startup");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
