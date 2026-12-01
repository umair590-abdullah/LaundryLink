
package com.laundrylink.ui.staff;

import com.laundrylink.bl.controller.AssignServicesController;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** UC8: assign services, staff and optional equipment to received laundry. */
public class AssignServicesScreen extends UseCaseScreen {
    private final AssignServicesController controller =
        new AssignServicesController();

    private List<Map<String, Object>> orders = List.of();
    private List<Map<String, Object>> items = List.of();
    private List<Map<String, Object>> services = List.of();
    private List<Map<String, Object>> staff = List.of();
    private List<Map<String, Object>> machines = List.of();

    @Override
    public String title() {
        return "Assign laundry services";
    }

    @Override
    public Node build() {
        Label heading = new Label(title());
        heading.getStyleClass().add("page-title");

        TableView<Map<String, Object>> orderList = new TableView<>();
        orderList.setPrefHeight(130);
        orderList.getColumns().add(mapColumn("Order", "id", value -> "LL-" + value));
        orderList.getColumns().add(mapColumn("Customer", "customer", AssignServicesScreen::display));

        TableView<Map<String, Object>> itemList = new TableView<>();
        itemList.setPrefHeight(130);
        itemList.getColumns().add(mapColumn("Item", "item_type", AssignServicesScreen::display));
        itemList.getColumns().add(mapColumn("Quantity", "quantity", AssignServicesScreen::display));
        itemList.getColumns().add(mapColumn("Preferred service", "service", AssignServicesScreen::display));

        ComboBox<String> serviceBox = new ComboBox<>();
        serviceBox.setPromptText("Service");

        ComboBox<String> staffBox = new ComboBox<>();
        staffBox.setPromptText("Staff member");

        ComboBox<String> equipmentBox = new ComboBox<>();
        equipmentBox.setPromptText("Optional equipment");

        TextField priority = new TextField("0");
        priority.setPromptText("Priority");
        priority.setPrefColumnCount(6);

        Label message = new Label("Select a Received order.");

        try {
            orders = controller.received();
            services = controller.services();
            staff = controller.staffList();
            machines = controller.equipment();

            orderList.getItems().setAll(orders);

            services.forEach(x ->
                serviceBox.getItems().add(
                    x.get("name") + " [" + x.get("availability_status") + "]"
                )
            );

            staff.forEach(x ->
                staffBox.getItems().add(x.get("name").toString())
            );

            machines.forEach(x ->
                equipmentBox.getItems().add(
                    x.get("name") + " (" + x.get("id") + ")"
                )
            );

            if (orders.isEmpty()) {
                message.setText(
                    "No Received orders are currently available."
                );
            }
        } catch (Exception ex) {
            message.setText(
                "Could not load assignment data: " + safeMessage(ex)
            );
        }

        orderList.getSelectionModel().selectedIndexProperty()
            .addListener((obs, oldValue, newValue) -> {
                int index = newValue.intValue();

                itemList.getItems().clear();
                items = List.of();

                if (index < 0 || index >= orders.size()) {
                    return;
                }

                try {
                    items = controller.items(
                        ((Number) orders.get(index).get("id")).intValue()
                    );

                    itemList.getItems().setAll(items);

                    message.setText(
                        items.isEmpty()
                            ? "This order has no assignable items."
                            : "Select an item, service and staff member."
                    );
                } catch (Exception ex) {
                    message.setText(
                        "Could not load order items: " + safeMessage(ex)
                    );
                }
            });

        Button assign = new Button("Assign selected item");
        assign.setOnAction(e -> runAction(message, () -> {
            int oi = orderList.getSelectionModel().getSelectedIndex();
            int ii = itemList.getSelectionModel().getSelectedIndex();
            int si = serviceBox.getSelectionModel().getSelectedIndex();
            int ti = staffBox.getSelectionModel().getSelectedIndex();
            int ei = equipmentBox.getSelectionModel().getSelectedIndex();

            if (oi < 0 || ii < 0 || si < 0 || ti < 0) {
                throw new IllegalArgumentException(
                    "Choose an order, item, service and staff member."
                );
            }

            int selectedPriority;

            try {
                selectedPriority = Integer.parseInt(
                    priority.getText().trim()
                );
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(
                    "Priority must be a whole number."
                );
            }

            if (selectedPriority < 0) {
                throw new IllegalArgumentException(
                    "Priority cannot be negative."
                );
            }

            var item = items.get(ii);
            var service = services.get(si);
            var employee = staff.get(ti);

            Integer machine = ei < 0
                ? null
                : ((Number) machines.get(ei).get("id")).intValue();

            controller.assign(
                ((Number) orders.get(oi).get("id")).intValue(),
                ((Number) item.get("id")).intValue(),
                ((Number) service.get("id")).intValue(),
                ((Number) employee.get("id")).intValue(),
                machine,
                selectedPriority,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(3)
            );

            return "Assignment saved.";
        }));

        Button processing = new Button(
            "Confirm assignment → Processing"
        );

        processing.setOnAction(e -> runAction(message, () -> {
            int id = selectedOrder(orderList);
            controller.confirmAssignment(id);
            return "Order moved to Processing.";
        }));

        Button ready = new Button("Mark processed → Ready");
        ready.setOnAction(e -> runAction(message, () -> {
            int id = selectedOrder(orderList);
            controller.markProcessed(id);
            return "Order marked Ready; customer notification was requested.";
        }));

        Button cannotCollect = new Button("Customer cannot collect");
        cannotCollect.setOnAction(e -> runAction(message, () -> {
            controller.customerCannotCollect(selectedOrder(orderList));
            return "Order remains Ready for customer collection.";
        }));

        Button handover = new Button("Confirm handover / complete");
        handover.setOnAction(e -> runAction(message, () -> {
            controller.handover(selectedOrder(orderList));
            return "Handover recorded; order completed.";
        }));

        return new VBox(
            9,
            heading,
            new Label("Received orders"),
            orderList,
            new Label("Order items"),
            itemList,
            new HBox(8, serviceBox, staffBox, equipmentBox, priority),
            new HBox(8, assign, processing, ready),
            new HBox(8, cannotCollect, handover),
            message
        );
    }

    private int selectedOrder(TableView<Map<String,Object>> list) {
        int index = list.getSelectionModel().getSelectedIndex();

        if (index < 0 || index >= orders.size()) {
            throw new IllegalArgumentException("Select an order first.");
        }

        return ((Number) orders.get(index).get("id")).intValue();
    }

    private static TableColumn<Map<String,Object>,String> mapColumn(String title, String key, java.util.function.Function<Object,String> display) {
        TableColumn<Map<String,Object>,String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(display.apply(cell.getValue().get(key))));
        return column;
    }
    private static String display(Object value) { return value == null ? "—" : value.toString(); }

    private void runAction(Label message, UiAction action) {
        try {
            message.setText(action.run());
        } catch (Exception ex) {
            message.setText("Action failed: " + safeMessage(ex));
        }
    }

    private String safeMessage(Exception ex) {
        return ex.getMessage() == null
            ? ex.getClass().getSimpleName()
            : ex.getMessage();
    }

    @FunctionalInterface
    private interface UiAction {
        String run() throws Exception;
    }
}
