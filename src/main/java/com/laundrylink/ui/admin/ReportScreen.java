package com.laundrylink.ui.admin;

import com.laundrylink.bl.controller.ReportController;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.Map;

/** UC11 preview and export of admin reports. */
public class ReportScreen extends UseCaseScreen {
    private final ReportController controller = new ReportController();
    @Override public String title() { return "Generate performance report"; }

    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        ComboBox<String> type = new ComboBox<>(); type.getItems().addAll("Daily Orders", "Pending Payments", "Completed Orders", "Revenue", "Cancellations"); type.setValue("Daily Orders");
        DatePicker from = new DatePicker(LocalDate.now().minusDays(7)), to = new DatePicker(LocalDate.now());
        ComboBox<String> status = new ComboBox<>(); status.getItems().addAll("All", "Pending", "Received", "Processing", "Ready"); status.setValue("All");
        ComboBox<ReportController.ReportFormat> format = new ComboBox<>(); format.getItems().addAll(ReportController.ReportFormat.values()); format.setValue(ReportController.ReportFormat.CSV);
        TableView<Map<String,Object>> preview = new TableView<>(); preview.setPrefHeight(380);
        Label summary = new Label("No preview loaded.");
        Label msg = new Label("Choose a report and date range.");
        Button export = new Button("Export report"); export.setDisable(true); export.getStyleClass().add("button-secondary");
        Button show = new Button("Preview"); show.getStyleClass().add("button-primary");
        show.setOnAction(e -> {
            try {
                var rows = controller.preview(type.getValue(), from.getValue(), to.getValue(), status.getValue().equals("All") ? "" : status.getValue());
                preview.getItems().clear(); preview.getColumns().clear();
                if (!rows.isEmpty()) {
                    for (String key : rows.get(0).keySet()) {
                        TableColumn<Map<String,Object>,String> column = new TableColumn<>(header(key));
                        column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(formatValue(cell.getValue().get(key))));
                        preview.getColumns().add(column);
                    }
                    preview.getItems().setAll(rows.stream().limit(50).toList());
                }
                summary.setText("Rows: " + rows.size() + (rows.size() > 50 ? "  ·  Showing first 50" : ""));
                export.setDisable(rows.isEmpty()); msg.setText(rows.isEmpty() ? "No records found; export is disabled." : "Preview ready.");
            } catch (Exception ex) { preview.getItems().clear(); preview.getColumns().clear(); summary.setText("No preview loaded."); export.setDisable(true); msg.setText(ex.getMessage()); }
        });
        export.setOnAction(e -> { try { var path = controller.export(type.getValue(), from.getValue(), to.getValue(), status.getValue().equals("All") ? "" : status.getValue(), format.getValue()); msg.setText("Report saved: " + path); } catch (Exception ex) { msg.setText(ex.getMessage()); } });
        return new VBox(12, heading, new HBox(8, type, from, to, status, format), new HBox(8, show, export), summary, preview, msg);
    }

    private static String header(String key) {
        String spaced = key.replace('_', ' ');
        return spaced.isEmpty() ? spaced : Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
    private static String formatValue(Object value) {
        if (value == null) return "—";
        if (value instanceof java.sql.Timestamp timestamp) return timestamp.toLocalDateTime().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a"));
        if (value instanceof java.time.LocalDateTime dateTime) return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a"));
        return value.toString();
    }
}
