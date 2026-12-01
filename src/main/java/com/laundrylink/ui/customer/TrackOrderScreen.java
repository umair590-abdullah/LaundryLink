package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.TrackingController;
import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** UC3 screen: one order ID at a time, loaded only through TrackingController. */
public class TrackOrderScreen extends UseCaseScreen {
    private final TrackingController controller = new TrackingController();
    public TrackOrderScreen() { }
    @Override public String title() { return "Track order"; }
    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        Label message = new Label(controller.trackOrder());
        TextField orderId = new TextField(); orderId.setPromptText("Order ID (LL-1001 or 1001)"); orderId.getStyleClass().add("form-field");
        Button search = new Button("Find order"); search.getStyleClass().add("button-primary");
        TextArea details = new TextArea(); details.setEditable(false); details.setWrapText(true); details.setPrefRowCount(7);
        search.setOnAction(event -> {
            try {
                var found = controller.submitOrderID(orderId.getText());
                if (found.isEmpty()) {
                    details.clear(); showMessage(message, controller.displayOrderNotFoundMessage(), false);
                } else {
                    Order order = found.get(); details.setText(controller.detailsFor(order));
                    showMessage(message, "Order found in your account.", true);
                }
            } catch (DatabaseException exception) {
                details.clear(); showMessage(message, "Could not load the order. Check the database connection and try again.", false);
            } catch (RuntimeException exception) {
                details.clear(); showMessage(message, exception.getMessage() == null ? controller.displayInvalidOrderIDMessage() : exception.getMessage(), false);
            }
        });
        VBox root = new VBox(12, heading, message, new HBox(10, orderId, search), details);
        root.setPadding(new Insets(8));
        return root;
    }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text); label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
    }
}
