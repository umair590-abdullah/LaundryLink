package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.OrderController;
import com.laundrylink.bl.controller.OrderController.OrderSummary;
import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.LaundryService;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderItem;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** UC2 screen. This view calls OrderController and contains no SQL. */
public class PlaceOrderScreen extends UseCaseScreen {
    private final OrderController controller = new OrderController();
    private Order draft;
    public PlaceOrderScreen() { }

    @Override public String title() { return "Place order"; }
    @Override public Node build() {
        draft = controller.placeOrder();
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        Label message = new Label(controller.displayAvailableServices());
        ComboBox<LaundryService> service = new ComboBox<>(); service.setPromptText("Available service"); service.setMaxWidth(Double.MAX_VALUE);
        try { service.setItems(FXCollections.observableArrayList(controller.displayAvailableServices(controller.availableServices()))); }
        catch (RuntimeException exception) { showMessage(message, "Could not load services. Check the database and try again.", false); }
        service.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(LaundryService value) { return value == null ? "" : value.getName() + " — Rs " + value.getPricePerItem().toPlainString(); }
            @Override public LaundryService fromString(String value) { return null; }
        });
        TextField itemType = new TextField(); itemType.setPromptText("Item type (e.g. Shirt)"); itemType.getStyleClass().add("form-field");
        TextField quantity = new TextField(); quantity.setPromptText("Quantity"); quantity.getStyleClass().add("form-field");
        itemType.setPrefWidth(190); quantity.setPrefWidth(100); service.setPrefWidth(270);
        TextArea instructions = new TextArea(); instructions.setPromptText("Special instructions (optional)"); instructions.setPrefRowCount(2); instructions.setWrapText(true);
        ObservableList<OrderItem> cart = FXCollections.observableArrayList();
        TableView<OrderItem> table = createCartTable(); table.setItems(cart); table.setPrefHeight(190);
        Label bill = new Label("Bill: not reviewed");
        bill.getStyleClass().add("bill-highlight");
        Button add = new Button("Add item");
        add.getStyleClass().add("button-secondary");
        Button review = new Button("Review order");
        Button confirm = new Button("Confirm order"); confirm.getStyleClass().add("button-primary"); confirm.setDisable(true);
        Button discard = new Button("Cancel draft");
        discard.getStyleClass().add("button-danger");
        add.setOnAction(event -> {
            try {
                if (service.getValue() == null) throw new ValidationException(controller.displayServiceUnavailable());
                int count = Integer.parseInt(quantity.getText().trim());
                OrderItem added = controller.selectItems(draft, service.getValue().getId(), itemType.getText(), count, instructions.getText());
                cart.add(added); quantity.clear(); instructions.clear(); bill.setText("Bill: review the order to see the total.");
                confirm.setDisable(true); showMessage(message, controller.confirmItemSelection(), true);
            } catch (NumberFormatException exception) { showMessage(message, controller.displayInvalidItemWarning(), false); }
            catch (RuntimeException exception) { showMessage(message, friendly(exception), false); }
        });
        review.setOnAction(event -> {
            try {
                OrderSummary summary = controller.reviewOrder(draft);
                bill.setText(controller.displayOrderSummary(summary.items(), summary.bill()));
                confirm.setDisable(false); showMessage(message, "Review the quantities and service prices, then confirm.", true);
            } catch (RuntimeException exception) { showMessage(message, friendly(exception), false); }
        });
        confirm.setOnAction(event -> {
            try {
                Order created = controller.confirmOrder(draft);
                cart.clear();
                bill.setText(controller.displayOrderConfirmation(created));
                showMessage(message, controller.displayOrderCreatedSuccessfully(), true);
                add.setDisable(true); review.setDisable(true); confirm.setDisable(true); discard.setDisable(true);
                VBox root = (VBox) heading.getParent();
                controller.makePayment(created.getId());
                MakePaymentScreen paymentScreen = new MakePaymentScreen();
                Label confirmation = new Label(controller.displayOrderConfirmation(created));
                confirmation.setWrapText(true); confirmation.getStyleClass().add("message-success");
                root.getChildren().setAll(heading, confirmation, paymentScreen.buildForOrder(created.getId()));
            } catch (DatabaseException exception) {
                showMessage(message, controller.displayOrderPlacementFailure() + "\n" + friendly(exception), false);
            } catch (RuntimeException exception) { showMessage(message, friendly(exception), false); }
        });
        discard.setOnAction(event -> {
            controller.discardDraft(draft); cart.clear(); draft = controller.placeOrder();
            bill.setText("Bill: not reviewed"); confirm.setDisable(true);
            showMessage(message, "Draft discarded. No order was created.", true);
        });
        HBox row = new HBox(10, itemType, quantity, service);
        VBox root = new VBox(12, heading, message, row, instructions, new HBox(8, add, review, confirm, discard), table, bill);
        root.setPadding(new Insets(8));
        return root;
    }

    private static TableView<OrderItem> createCartTable() {
        TableView<OrderItem> table = new TableView<>();
        table.getColumns().add(column("Item", value -> value.getItemType()));
        table.getColumns().add(column("Service", value -> value.getPreferredService().getName()));
        table.getColumns().add(column("Qty", value -> Integer.toString(value.getQuantity())));
        table.getColumns().add(column("Unit price", value -> "Rs " + value.getUnitPrice().toPlainString()));
        table.getColumns().add(column("Subtotal", value -> "Rs " + value.calculateSubtotal().toPlainString()));
        table.getColumns().add(column("Instructions", OrderItem::getSpecialInstructions));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return table;
    }
    private static TableColumn<OrderItem, String> column(String title, java.util.function.Function<OrderItem,String> getter) {
        TableColumn<OrderItem, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new javafx.beans.property.ReadOnlyStringWrapper(getter.apply(data.getValue())));
        return col;
    }
    private static String friendly(RuntimeException exception) {
        return exception.getMessage() == null ? "Something went wrong. Please try again." : exception.getMessage();
    }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text); label.setWrapText(true); label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
    }
}
