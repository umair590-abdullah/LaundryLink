package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.FeedbackController;
import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.Reaction;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/** UC5 screen limits feedback to the current customer's completed eligible orders. */
public class SubmitFeedbackScreen extends UseCaseScreen {
    private final FeedbackController controller = new FeedbackController();
    public SubmitFeedbackScreen() { }
    @Override public String title() { return "Submit feedback"; }
    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        Label message = new Label(controller.displayFeedbackForm());
        TableView<Order> orders = new TableView<>(); orders.setPrefHeight(200);
        orders.getColumns().add(column("Completed order", order -> order.getDisplayId()));
        orders.getColumns().add(column("Bill", order -> "Rs " + order.getTotalAmount().toPlainString()));
        ComboBox<Reaction> reaction = new ComboBox<>(FXCollections.observableArrayList(Reaction.values()));
        reaction.setPromptText("Required reaction"); reaction.setMaxWidth(250);
        reaction.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Reaction value) { return value == null ? "" : value.name().charAt(0) + value.name().substring(1).toLowerCase(); }
            @Override public Reaction fromString(String value) { return null; }
        });
        TextArea comments = new TextArea(); comments.setPromptText("Comments (optional, up to 250 characters)"); comments.setWrapText(true); comments.setPrefRowCount(4);
        Button submit = new Button("Submit feedback"); submit.getStyleClass().add("button-primary");
        Runnable reload = () -> {
            try {
                orders.setItems(FXCollections.observableArrayList(controller.eligibleOrders()));
                if (orders.getItems().isEmpty()) showMessage(message, "No completed orders are currently eligible for feedback.", true);
            } catch (RuntimeException exception) { showMessage(message, "Could not load eligible orders. Check the database and try again.", false); }
        };
        submit.setOnAction(event -> {
            Order order = orders.getSelectionModel().getSelectedItem();
            if (order == null) { showMessage(message, "Select a completed order first.", false); return; }
            String validation = controller.enterFeedback(order.getId(), reaction.getValue(), comments.getText());
            if (!validation.equals("Feedback is valid.")) { showMessage(message, validation, false); return; }
            try {
                controller.submitFeedback(order.getId(), reaction.getValue(), comments.getText());
                showMessage(message, controller.displayFeedbackConfirmation(), true);
                reaction.setValue(null); comments.clear(); reload.run();
            } catch (DatabaseException exception) {
                showMessage(message, controller.displaySubmissionFailure() + " Try again when the database is available.", false);
            } catch (RuntimeException exception) {
                showMessage(message, exception.getMessage() == null ? controller.displaySubmissionFailure() : exception.getMessage(), false);
            }
        });
        VBox root = new VBox(12, heading, message, orders, reaction, comments, submit);
        root.setPadding(new Insets(8)); reload.run();
        return root;
    }
    private static TableColumn<Order,String> column(String title, java.util.function.Function<Order,String> value) {
        TableColumn<Order,String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text); label.setWrapText(true); label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
    }
}
