package com.laundrylink.ui.common;

import javafx.scene.control.TableCell;

/** Display-only colored badge for an existing status label. */
public final class StatusBadgeCell<T> extends TableCell<T, String> {
    @Override protected void updateItem(String value, boolean empty) {
        super.updateItem(value, empty);
        setText(empty ? null : value);
        getStyleClass().removeAll("status-badge", "status-pending", "status-received", "status-processing", "status-ready", "status-completed", "status-cancelled", "status-paid", "status-unpaid", "status-pendingcash", "status-refundpending");
        if (!empty && value != null) {
            getStyleClass().add("status-badge");
            getStyleClass().add("status-" + value.replaceAll("[^A-Za-z]", "").toLowerCase(java.util.Locale.ROOT));
        }
    }
}
