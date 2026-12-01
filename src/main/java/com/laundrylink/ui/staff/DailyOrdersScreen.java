
package com.laundrylink.ui.staff;

import com.laundrylink.bl.controller.DailyOrdersController;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** UC9: read-only daily workload with a managed one-minute refresh. */
public class DailyOrdersScreen extends UseCaseScreen {
    private final DailyOrdersController controller =
        new DailyOrdersController();

    private Timeline refreshTimer;
    private List<Map<String, Object>> currentRows = List.of();

    private TableView<Map<String, Object>> results;
    private Label details;
    private Label message;
    private ComboBox<String> status;
    private TextField search;

    @Override
    public String title() {
        return "View daily orders";
    }

    @Override
    public void onLeaving() {
        if (refreshTimer != null) {
            refreshTimer.stop();
            refreshTimer = null;
        }
    }

    @Override
    public Node build() {
        Label heading = new Label(title());
        heading.getStyleClass().add("page-title");

        status = new ComboBox<>();
        status.getItems().addAll(
            "All", "Pending", "Received", "Processing", "Ready"
        );
        status.setValue("All");

        search = new TextField();
        search.setPromptText("Order ID or customer");

        results = new TableView<>();
        results.setPrefHeight(260);
        results.getColumns().add(mapColumn("Order", "id", v -> "LL-" + v));
        results.getColumns().add(statusColumn());
        results.getColumns().add(mapColumn("Customer", "customer", Object::toString));
        results.getColumns().add(mapColumn("Target completion", "target_completion_time", DailyOrdersScreen::displayDate));
        TableColumn<Map<String, Object>, String> overdueColumn = mapColumn("Due", "target_completion_time", v -> "");
        overdueColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                Map<String,Object> row = empty || getIndex() >= results.getItems().size() ? null : results.getItems().get(getIndex());
                boolean overdue = row != null && isOverdue(row);
                setText(empty ? null : overdue ? "OVERDUE" : "On track");
                getStyleClass().removeAll("status-badge", "status-cancelled", "status-ready");
                if (!empty) { getStyleClass().add("status-badge"); getStyleClass().add(overdue ? "status-cancelled" : "status-ready"); }
            }
        });
        results.getColumns().add(overdueColumn);
        results.setRowFactory(table -> new TableRow<>() {
            @Override protected void updateItem(Map<String,Object> row, boolean empty) {
                super.updateItem(row, empty);
                setStyle(!empty && row != null && isOverdue(row) ? "-fx-background-color: #FFF0EE;" : "");
            }
        });

        details = new Label("Select an order to view its details.");
        details.setWrapText(true);

        message = new Label();

        results.getSelectionModel().selectedIndexProperty()
            .addListener((obs, oldValue, newValue) -> {
                int index = newValue.intValue();

                if (index >= 0 && index < currentRows.size()) {
                    var row = currentRows.get(index);

                    try {
                        details.setText(
                            "Order LL-" + row.get("id")
                            + "\nItems, services, instructions and customer contact:\n"
                            + controller.details(
                                ((Number) row.get("id")).intValue()
                            )
                        );
                    } catch (Exception ex) {
                        details.setText(
                            "Could not load order details: "
                            + safeMessage(ex)
                        );
                    }
                } else {
                    details.setText(
                        "Select an order to view its details."
                    );
                }
            });

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> load());

        status.setOnAction(e -> load());
        search.setOnAction(e -> load());

        refreshTimer = new Timeline(
            new KeyFrame(Duration.seconds(60), e -> load())
        );

        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();

        load();

        return new VBox(
            9,
            heading,
            new HBox(8, status, search, refresh),
            results,
            details,
            message
        );
    }

    private void load() {
        try {
            String filter =
                status.getValue() == null || status.getValue().equals("All")
                    ? ""
                    : status.getValue();

            currentRows = controller.list(filter, search.getText());
            results.getItems().clear();

            results.getItems().setAll(currentRows);

            message.setText(
                currentRows.isEmpty()
                    ? "No orders match the selected filters."
                    : "Showing " + currentRows.size()
                      + " order(s). Auto-refresh: 60 seconds."
            );

        } catch (Exception ex) {
            message.setText(
                "Could not load daily orders: " + safeMessage(ex)
            );
        }
    }

    private String safeMessage(Exception ex) {
        return ex.getMessage() == null
            ? ex.getClass().getSimpleName()
            : ex.getMessage();
    }

    private static TableColumn<Map<String,Object>,String> mapColumn(String title, String key, java.util.function.Function<Object,String> display) {
        TableColumn<Map<String,Object>,String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(cell.getValue().get(key) == null ? "—" : display.apply(cell.getValue().get(key))));
        return column;
    }
    private static TableColumn<Map<String,Object>,String> statusColumn() {
        TableColumn<Map<String,Object>,String> column = mapColumn("Status", "order_status", Object::toString);
        column.setCellFactory(col -> new com.laundrylink.ui.common.StatusBadgeCell<>());
        return column;
    }
    private static boolean isOverdue(Map<String,Object> row) {
        Object target = row.get("target_completion_time");
        return target != null && target.toString().compareTo(LocalDateTime.now().toString()) < 0
            && !"Ready".equalsIgnoreCase(String.valueOf(row.get("order_status")))
            && !"Completed".equalsIgnoreCase(String.valueOf(row.get("order_status")));
    }
    private static String displayDate(Object value) {
        if (value == null) return "—";
        try { return java.time.LocalDateTime.parse(value.toString()).format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a")); }
        catch (java.time.format.DateTimeParseException ex) { return value.toString(); }
    }
}
