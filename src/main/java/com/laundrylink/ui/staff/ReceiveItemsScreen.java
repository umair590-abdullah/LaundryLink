
package com.laundrylink.ui.staff;

import com.laundrylink.bl.controller.ReceiveItemsController;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** UC7: staff checks in laundry and verifies item quantities. */
public class ReceiveItemsScreen extends UseCaseScreen {
    private final ReceiveItemsController controller = new ReceiveItemsController();
    private List<Map<String, Object>> pending = List.of();
    private int lockedOrderId = -1;

    @Override public String title() { return "Receive laundry items"; }

    @Override public void onLeaving() {
        releaseCurrentLock();
    }

    private void releaseCurrentLock() {
        if (lockedOrderId >= 0) {
            try {
                controller.release(lockedOrderId);
            } finally {
                lockedOrderId = -1;
            }
        }
    }

    @Override public Node build() {
        Label heading = new Label(title());
        heading.getStyleClass().add("page-title");

        TextField search = new TextField();
        search.setPromptText("Search customer name or email");

        TableView<Map<String, Object>> orders = new TableView<>();
        orders.setPrefHeight(150);
        orders.getColumns().add(mapColumn("Order", "id", value -> "LL-" + value));
        orders.getColumns().add(mapColumn("Customer", "customer", ReceiveItemsScreen::display));
        orders.getColumns().add(mapColumn("Received", "order_date", ReceiveItemsScreen::displayDate));

        TextArea details = new TextArea();
        details.setEditable(false);
        details.setPrefRowCount(7);

        TextField counts = new TextField();
        counts.setPromptText("One counted quantity per item, comma separated");

        Label status = new Label("Pending orders appear oldest first.");

        Runnable refresh = () -> {
            try {
                pending = controller.listPending(search.getText());
                orders.getItems().setAll(pending);

                status.setText(
                    pending.isEmpty()
                        ? "No pending orders found."
                        : pending.size() + " pending order(s) found."
                );
            } catch (Exception ex) {
                status.setText("Could not load orders: " + safeMessage(ex));
            }
        };

        Button find = new Button("Search / refresh");
        find.getStyleClass().add("button-primary");
        find.setOnAction(e -> refresh.run());

        Button select = new Button("Lock selected order");
        select.setOnAction(e -> {
            try {
                int index = orders.getSelectionModel().getSelectedIndex();

                if (index < 0) {
                    throw new IllegalArgumentException("Select an order first.");
                }

                releaseCurrentLock();

                int id = ((Number) pending.get(index).get("id")).intValue();
                String result = controller.lock(id);
                status.setText(result);

                if (result != null && result.toLowerCase().contains("lock")) {
                    lockedOrderId = id;
                    details.setText(controller.items(id).toString());
                    counts.clear();
                }
            } catch (Exception ex) {
                status.setText("Could not lock order: " + safeMessage(ex));
            }
        });

        Button approve = new Button("Approve revised bill");
        approve.setOnAction(e -> {
            try {
                if (lockedOrderId < 0) {
                    throw new IllegalArgumentException("Lock an order first.");
                }

                var rows = controller.items(lockedOrderId);
                String raw = counts.getText().trim();

                if (raw.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Enter the counted quantity for every item."
                    );
                }

                String[] values = raw.split(",", -1);

                if (values.length != rows.size()) {
                    throw new IllegalArgumentException(
                        "Enter exactly " + rows.size()
                        + " comma-separated quantities, one for each item."
                    );
                }

                Map<Integer, Integer> quantities = new HashMap<>();

                for (int i = 0; i < rows.size(); i++) {
                    int quantity;

                    try {
                        quantity = Integer.parseInt(values[i].trim());
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException(
                            "Quantity " + (i + 1) + " must be a whole number."
                        );
                    }

                    if (quantity < 0) {
                        throw new IllegalArgumentException(
                            "Quantities cannot be negative."
                        );
                    }

                    quantities.put(
                        ((Number) rows.get(i).get("id")).intValue(),
                        quantity
                    );
                }

                var bill = controller.reviewCounts(
                    lockedOrderId, quantities, true
                );

                details.setText(
                    "Revised bill: " + bill
                    + "\nItems: " + controller.items(lockedOrderId)
                );

                status.setText(
                    "Revised quantities approved and bill recalculated."
                );
            } catch (Exception ex) {
                status.setText(
                    "Could not approve quantities: " + safeMessage(ex)
                );
            }
        });

        Button reject = new Button("Reject changes / release lock");
        reject.setOnAction(e -> {
            try {
                releaseCurrentLock();
                status.setText(
                    "Lock released. No revised quantities were approved."
                );
            } catch (Exception ex) {
                status.setText(
                    "Could not release lock: " + safeMessage(ex)
                );
            }
        });

        Button receive = new Button("Confirm reception");
        receive.getStyleClass().add("button-primary");
        receive.setOnAction(e -> {
            try {
                if (lockedOrderId < 0) {
                    throw new IllegalArgumentException("Lock an order first.");
                }

                int id = lockedOrderId;
                controller.confirmReception(id);
                lockedOrderId = -1;

                details.clear();
                counts.clear();

                status.setText("Items received successfully.");
                refresh.run();
            } catch (Exception ex) {
                status.setText(
                    "Could not confirm reception: " + safeMessage(ex)
                );
            }
        });

        refresh.run();

        VBox root = new VBox(
            10,
            heading,
            new HBox(8, search, find),
            orders,
            select,
            new Label("Items, services and quantities:"),
            details,
            counts,
            new HBox(8, approve, reject, receive),
            status
        );

        root.setFillWidth(true);
        return root;
    }

    private String safeMessage(Exception ex) {
        return ex.getMessage() == null
            ? ex.getClass().getSimpleName()
            : ex.getMessage();
    }

    private static TableColumn<Map<String,Object>,String> mapColumn(String title, String key, java.util.function.Function<Object,String> display) {
        TableColumn<Map<String,Object>,String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(display.apply(cell.getValue().get(key))));
        return column;
    }
    private static String display(Object value) { return value == null ? "—" : value.toString(); }
    private static String displayDate(Object value) {
        if (value == null) return "—";
        try { return java.time.LocalDateTime.parse(value.toString()).format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a")); }
        catch (java.time.format.DateTimeParseException ex) { return value.toString(); }
    }
}
