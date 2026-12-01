package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.CancellationController;
import com.laundrylink.bl.controller.CancellationController.CancellationResult;
import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.ui.common.UseCaseScreen;
import com.laundrylink.ui.common.StatusBadgeCell;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** UC4 screen lists the signed-in customer's orders and confirms before changing one. */
public class CancelOrderScreen extends UseCaseScreen {
    private final CancellationController controller = new CancellationController();
    public CancelOrderScreen() { }
    @Override public String title() { return "Cancel order"; }
    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        Label message = new Label("Select one of your orders to review its cancellation options.");
        TableView<Order> table = new TableView<>(); table.setPrefHeight(250);
        table.getColumns().add(column("Order", order -> order.getDisplayId()));
        table.getColumns().add(badgeColumn("Status", order -> order.getOrderStatus().getLabel()));
        table.getColumns().add(badgeColumn("Payment", order -> order.getPaymentStatus().getLabel()));
        table.getColumns().add(column("Bill", order -> "Rs " + order.getTotalAmount().toPlainString()));
        Button refresh = new Button("Refresh");
        Button cancel = new Button("Cancel selected order"); cancel.getStyleClass().add("button-danger"); cancel.setDisable(true);
        Label details = new Label(); details.setWrapText(true);
        Runnable reload = () -> {
            try { table.setItems(FXCollections.observableArrayList(controller.customerOrders())); showMessage(message, "Your orders are loaded.", true); }
            catch (RuntimeException exception) { showMessage(message, "Could not load your orders. Check the database and try again.", false); }
        };
        refresh.setOnAction(event -> reload.run());
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, selected) -> {
            cancel.setDisable(selected == null);
            if (selected == null) { details.setText(""); return; }
            try {
                Order owned = controller.selectOrder(selected.getId());
                details.setText(controller.displayOrderDetails(owned));
                String prompt = controller.cancelOrder(owned.getId());
                cancel.setDisable(prompt.equals(controller.displayCancellationNotAllowedMessage()));
                showMessage(message, cancel.isDisabled() ? prompt : "This order can be cancelled. Review the refund note before confirming.", !cancel.isDisabled());
            } catch (RuntimeException exception) { details.setText(""); cancel.setDisable(true); showMessage(message, "Order not found in your account.", false); }
        });
        cancel.setOnAction(event -> {
            Order selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try {
                String prompt = controller.cancelOrder(selected.getId());
                if (prompt.equals(controller.displayCancellationNotAllowedMessage())) { showMessage(message, prompt, false); return; }
                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, prompt, ButtonType.YES, ButtonType.NO);
                confirmation.setTitle("Confirm cancellation"); confirmation.setHeaderText("Cancel " + selected.getDisplayId() + "?");
                ButtonType answer = confirmation.showAndWait().orElse(ButtonType.NO);
                if (answer != ButtonType.YES) {
                    showMessage(message, controller.declineCancellation(), true);
                    return;
                }
                CancellationResult result = controller.confirmCancellation(selected.getId());
                showMessage(message, result.message(), result.success());
                reload.run(); details.setText(""); cancel.setDisable(true);
            } catch (DatabaseException exception) {
                showMessage(message, controller.displayCancellationFailure() + " Your order was left unchanged.", false);
            } catch (RuntimeException exception) {
                showMessage(message, exception.getMessage() == null ? "Cancellation failed. Please try again." : exception.getMessage(), false);
            }
        });
        VBox root = new VBox(12, heading, message, new HBox(8, refresh), table, details, cancel);
        root.setPadding(new Insets(8)); reload.run();
        return root;
    }
    private static TableColumn<Order,String> column(String title, java.util.function.Function<Order,String> value) {
        TableColumn<Order,String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }
    private static TableColumn<Order,String> badgeColumn(String title, java.util.function.Function<Order,String> value) {
        TableColumn<Order,String> column = column(title, value);
        column.setCellFactory(c -> new StatusBadgeCell<>());
        return column;
    }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text); label.setWrapText(true); label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
    }
}
