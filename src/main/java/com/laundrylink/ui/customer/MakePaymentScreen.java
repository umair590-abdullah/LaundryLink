package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.PaymentController;
import com.laundrylink.bl.controller.PaymentController.PaymentOutcome;
import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.PaymentMethod;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** UC6 screen. Provider details are used only for the fake gateway and are never saved. */
public class MakePaymentScreen extends UseCaseScreen {
    private final PaymentController controller = new PaymentController();
    private int requestedOrderId;
    public MakePaymentScreen() { }

    /** Called by UC2 after an order is created; the regular constructor stays parameter-free. */
    public Node buildForOrder(int orderId) { requestedOrderId = orderId; return build(); }
    @Override public String title() { return "Make payment"; }

    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        Label message = new Label(controller.makePayment());
        ComboBox<Order> orders = new ComboBox<>(); orders.setPromptText("Choose one of your unpaid orders"); orders.setMaxWidth(420);
        orders.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Order value) { return value == null ? "" : value.getDisplayId() + " — Rs " + value.getTotalAmount().toPlainString() + " (" + value.getPaymentStatus().getLabel() + ")"; }
            @Override public Order fromString(String value) { return null; }
        });
        try { orders.setItems(FXCollections.observableArrayList(controller.unpaidOrders())); }
        catch (RuntimeException exception) { showMessage(message, "Could not load your orders. Check the database and try again.", false); }
        Label bill = new Label();
        bill.getStyleClass().add("bill-highlight");
        ComboBox<PaymentMethod> method = new ComboBox<>(FXCollections.observableArrayList(PaymentMethod.values()));
        method.setPromptText("Payment method"); method.setMaxWidth(320);
        method.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(PaymentMethod value) {
                if (value == null) return "";
                return value.getLabel() + (controller.isPaymentMethodAvailable(value) ? "" : " (unavailable)");
            }
            @Override public PaymentMethod fromString(String value) { return null; }
        });
        TextField card = new TextField(); card.setPromptText("16-digit card number");
        TextField expiry = new TextField(); expiry.setPromptText("Expiry MM/YY");
        PasswordField cvv = new PasswordField(); cvv.setPromptText("CVV (3 or 4 digits)");
        TextField phone = new TextField(); phone.setPromptText("Easypaisa phone (03XXXXXXXXX)");
        TextField iban = new TextField(); iban.setPromptText("Pakistan IBAN-like number");
        GridPane cardFields = fieldGrid(new String[]{"Card number", "Expiry", "CVV"}, new Node[]{card, expiry, cvv}); cardFields.setVisible(false); cardFields.setManaged(false);
        HBox phoneFields = new HBox(8, phone); phoneFields.setVisible(false); phoneFields.setManaged(false);
        HBox bankFields = new HBox(8, iban); bankFields.setVisible(false); bankFields.setManaged(false);
        Label methodHelp = new Label(); methodHelp.setWrapText(true);
        Button pay = new Button("Confirm payment"); pay.getStyleClass().add("button-primary");
        Button later = new Button("Pay later");
        later.getStyleClass().add("button-secondary");
        Button delivery = new Button("Cash on delivery");
        Button refresh = new Button("Refresh orders");
        Runnable showBill = () -> {
            Order selected = orders.getValue();
            if (selected == null) { bill.setText(""); pay.setDisable(true); later.setDisable(true); delivery.setDisable(true); return; }
            try {
                Order owned = controller.ownedOrder(selected.getId());
                bill.setText(controller.makePayment(owned.getId()) + "\nStatus: " + owned.getPaymentStatus().getLabel());
                boolean alreadyPaid = owned.getPaymentStatus() == PaymentStatus.PAID || owned.getPaymentStatus() == PaymentStatus.REFUNDED;
                pay.setDisable(alreadyPaid); later.setDisable(alreadyPaid); delivery.setDisable(alreadyPaid);
                if (alreadyPaid) showMessage(message, controller.displayAlreadyPaidMessage(), false);
                else showMessage(message, "Select a method, or choose Pay later / Cash on delivery.", true);
            } catch (RuntimeException exception) { bill.setText(""); showMessage(message, "Order not found in your account.", false); }
        };
        orders.setOnAction(event -> showBill.run());
        if (requestedOrderId > 0) {
            try {
                Order selected = controller.ownedOrder(requestedOrderId);
                if (!orders.getItems().stream().anyMatch(order -> order.getId() == requestedOrderId)) orders.getItems().add(selected);
                orders.getSelectionModel().select(selected);
                showBill.run();
            } catch (RuntimeException exception) { showMessage(message, "Order not found in your account.", false); }
        } else if (!orders.getItems().isEmpty()) orders.getSelectionModel().selectFirst();
        showBill.run();
        method.setOnAction(event -> {
            PaymentMethod selected = method.getValue();
            cardFields.setVisible(false); cardFields.setManaged(false);
            phoneFields.setVisible(false); phoneFields.setManaged(false);
            bankFields.setVisible(false); bankFields.setManaged(false);
            if (selected == null) return;
            try {
                methodHelp.setText(controller.selectPaymentMethod(selected));
                switch (selected) {
                    case CARD -> { cardFields.setVisible(true); cardFields.setManaged(true); }
                    case EASYPAISA -> { phoneFields.setVisible(true); phoneFields.setManaged(true); }
                    case BANK_TRANSFER -> { bankFields.setVisible(true); bankFields.setManaged(true); }
                    case CASH -> methodHelp.setText(controller.displayCashPaymentInstructions());
                }
                showMessage(message, methodHelp.getText(), true);
            } catch (RuntimeException exception) { methodHelp.setText(""); showMessage(message, controller.displayUnavailableMethodMessage(), false); }
        });
        pay.setOnAction(event -> {
            Order selected = orders.getValue(); PaymentMethod selectedMethod = method.getValue();
            if (selected == null) { showMessage(message, "Choose one of your orders first.", false); return; }
            String invalid = controller.enterPaymentDetails(selectedMethod, card.getText(), expiry.getText(), cvv.getText(), phone.getText(), iban.getText());
            if (invalid != null) { showMessage(message, controller.displayInvalidDetailsMessage(invalid), false); return; }
            PaymentOutcome result = controller.confirmPayment(selected.getId(), selectedMethod, card.getText(), expiry.getText(), cvv.getText(), phone.getText(), iban.getText());
            showBill.run();
            showPaymentResult(message, result);
        });
        later.setOnAction(event -> saveChoice(orders, message, false));
        delivery.setOnAction(event -> saveChoice(orders, message, true));
        refresh.setOnAction(event -> {
            try { orders.setItems(FXCollections.observableArrayList(controller.unpaidOrders())); if (!orders.getItems().isEmpty()) orders.getSelectionModel().selectFirst(); showBill.run(); }
            catch (RuntimeException exception) { showMessage(message, "Could not refresh your orders.", false); }
        });
        VBox root = new VBox(12, heading, message, orders, bill, method, methodHelp, cardFields, phoneFields, bankFields,
                new HBox(8, pay, later, delivery, refresh));
        root.setPadding(new Insets(8));
        return root;
    }

    private void saveChoice(ComboBox<Order> orders, Label message, boolean cashOnDelivery) {
        Order selected = orders.getValue();
        if (selected == null) { showMessage(message, "Choose one of your orders first.", false); return; }
        PaymentOutcome result = cashOnDelivery ? controller.cashOnDelivery(selected.getId()) : controller.payLater(selected.getId());
        showPaymentResult(message, result);
        if (result.success()) { message.setText(result.message()); orders.getItems().removeIf(order -> order.getId() == selected.getId()); }
    }
    private static GridPane fieldGrid(String[] labels, Node[] nodes) {
        GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(8);
        for (int i=0; i<labels.length; i++) { grid.add(new Label(labels[i]), 0, i); grid.add(nodes[i], 1, i); }
        return grid;
    }
    private static void showPaymentResult(Label label, PaymentOutcome result) { showMessage(label, result.message(), result.success()); }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text); label.setWrapText(true); label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
    }
}
