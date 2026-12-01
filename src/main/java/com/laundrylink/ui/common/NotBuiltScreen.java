package com.laundrylink.ui.common;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Reusable, intentionally empty screen for a use case not assigned yet. */
public class NotBuiltScreen extends UseCaseScreen {
    private final String title;
    public NotBuiltScreen(String title) { this.title = title; }
    @Override public String title() { return title; }
    @Override public Node build() {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        Label note = new Label("Not built yet");
        return new VBox(12, heading, note);
    }
}
