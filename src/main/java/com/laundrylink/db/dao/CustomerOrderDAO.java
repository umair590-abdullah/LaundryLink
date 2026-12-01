package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.model.LaundryService;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderItem;
import com.laundrylink.bl.model.OrderStatus;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.db.config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC transactions and customer-scoped reads for placing and tracking orders. */
public class CustomerOrderDAO {
    private final LaundryServiceDAO services = new LaundryServiceDAO();
    private final OrderDAO orders = new OrderDAO();

    public List<LaundryService> findAvailableServices() { return services.findAvailable(); }

    /** Rechecks prices/availability and saves an order plus all items as one transaction. */
    public Order createOrder(Customer customer, Order draft) {
        try (Connection connection = DatabaseConnection.getInstance().openConnection()) {
            connection.setAutoCommit(false);
            try {
                if (draft.getItems().isEmpty()) throw new IllegalArgumentException("Add at least one item before confirming the order.");
                LocalDateTime now = LocalDateTime.now();
                Order order = new Order(0, customer, now, OrderStatus.PENDING, PaymentStatus.UNPAID,
                        BigDecimal.ZERO, null, null, now, now.plusDays(2), null, false, null, 0);
                for (OrderItem item : draft.getItems()) {
                    LaundryService currentService = findAvailableService(connection, item.getPreferredServiceId());
                    if (currentService == null) throw new IllegalArgumentException("The service for “" + item.getItemType() + "” is no longer available. Choose another service.");
                    order.addItem(item.getItemType(), item.getQuantity(), item.getSpecialInstructions(),
                            currentService.getPricePerItem(), currentService);
                }
                order.calculateTotal();
                String orderSql = "INSERT INTO orders (customer_id,order_date,order_status,payment_status,total_amount,last_updated,target_completion_time,priority) VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement statement = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setInt(1, customer.getId());
                    statement.setObject(2, order.getDate());
                    statement.setString(3, order.getOrderStatus().getLabel());
                    statement.setString(4, order.getPaymentStatus().getStorageValue());
                    statement.setBigDecimal(5, order.getTotalAmount());
                    statement.setObject(6, order.getLastUpdated());
                    statement.setObject(7, order.getTargetCompletionTime());
                    statement.setInt(8, order.getPriority());
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("The database did not return an order number.");
                        order.setId(keys.getInt(1));
                    }
                }
                String itemSql = "INSERT INTO order_items (order_id,item_type,quantity,special_instructions,unit_price,subtotal,preferred_service_id) VALUES (?,?,?,?,?,?,?)";
                try (PreparedStatement statement = connection.prepareStatement(itemSql)) {
                    for (OrderItem item : order.getItems()) {
                        statement.setInt(1, order.getId());
                        statement.setString(2, item.getItemType());
                        statement.setInt(3, item.getQuantity());
                        statement.setString(4, item.getSpecialInstructions());
                        statement.setBigDecimal(5, item.getUnitPrice());
                        statement.setBigDecimal(6, item.calculateSubtotal());
                        statement.setInt(7, item.getPreferredServiceId());
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
                return order;
            } catch (RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw new DatabaseException("The order could not be placed. No order was saved. " + exception.getMessage(), exception);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("The order could not be placed. Check the database connection and try again. " + exception.getMessage(), exception);
        }
    }

    public List<Order> findOrdersForCustomer(int customerId) { return orders.findByCustomerId(customerId); }

    /** Order IDs are always looked up together with the signed-in customer's ID. */
    public Optional<Order> findOrderForCustomer(int customerId, int orderId) {
        String sql = "SELECT * FROM orders WHERE id=? AND customer_id=?";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, customerId);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return Optional.empty();
                Order order = mapOrder(row);
                String itemSql = "SELECT i.*, s.name AS service_name, s.description AS service_description, s.price_per_item AS service_price, s.availability_status AS service_availability FROM order_items i LEFT JOIN laundry_services s ON s.id=i.preferred_service_id WHERE i.order_id=? ORDER BY i.id";
                try (PreparedStatement items = connection.prepareStatement(itemSql)) {
                    items.setInt(1, orderId);
                    try (ResultSet itemRows = items.executeQuery()) {
                        while (itemRows.next()) {
                            LaundryService service = null;
                            int serviceId = itemRows.getInt("preferred_service_id");
                            if (!itemRows.wasNull()) service = new LaundryService(serviceId, itemRows.getString("service_name"),
                                    itemRows.getString("service_description"), itemRows.getBigDecimal("service_price"), itemRows.getString("service_availability"));
                            OrderItem item = new OrderItem(itemRows.getInt("id"), null, itemRows.getString("item_type"),
                                    itemRows.getInt("quantity"), itemRows.getString("special_instructions"), itemRows.getBigDecimal("unit_price"), service);
                            item.setOrderId(orderId);
                            order.attachLoadedItem(item);
                        }
                    }
                }
                order.setCustomerId(customerId);
                return Optional.of(order);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Could not load this order. " + exception.getMessage(), exception);
        }
    }

    public List<Order> findCompletedOrdersWithoutFeedback(int customerId) {
        String sql = "SELECT o.* FROM orders o LEFT JOIN feedback f ON f.order_id=o.id WHERE o.customer_id=? AND o.order_status='Completed' AND f.id IS NULL ORDER BY o.completed_date DESC, o.id DESC";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rows = statement.executeQuery()) {
                List<Order> result = new ArrayList<>();
                while (rows.next()) result.add(mapOrder(rows));
                return result;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Could not load completed orders for feedback. " + exception.getMessage(), exception);
        }
    }

    private LaundryService findAvailableService(Connection connection, Integer serviceId) throws SQLException {
        if (serviceId == null || serviceId <= 0) return null;
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM laundry_services WHERE id=? AND availability_status='Available' FOR UPDATE")) {
            statement.setInt(1, serviceId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? new LaundryService(row.getInt("id"), row.getString("name"), row.getString("description"),
                        row.getBigDecimal("price_per_item"), row.getString("availability_status")) : null;
            }
        }
    }

    static Order mapOrder(ResultSet row) throws SQLException {
        String payment = row.getString("payment_status");
        PaymentStatus paymentStatus = switch (payment) {
            case "PendingCash" -> PaymentStatus.PENDING_CASH;
            case "RefundPending" -> PaymentStatus.REFUND_PENDING;
            default -> PaymentStatus.valueOf(payment.toUpperCase());
        };
        Order order = new Order(row.getInt("id"), null, row.getTimestamp("order_date").toLocalDateTime(),
                OrderStatus.valueOf(row.getString("order_status").toUpperCase()), paymentStatus,
                row.getBigDecimal("total_amount"), dateTime(row, "received_date"), dateTime(row, "completed_date"),
                dateTime(row, "last_updated"), dateTime(row, "target_completion_time"), dateTime(row, "cancellation_date"),
                row.getBoolean("is_locked"), nullableInt(row, "locked_by_staff_id"), row.getInt("priority"));
        order.setCustomerId(row.getInt("customer_id"));
        return order;
    }

    private static LocalDateTime dateTime(ResultSet row, String name) throws SQLException {
        var value = row.getTimestamp(name);
        return value == null ? null : value.toLocalDateTime();
    }
    private static Integer nullableInt(ResultSet row, String name) throws SQLException {
        int value = row.getInt(name);
        return row.wasNull() ? null : value;
    }
    private static void rollback(Connection connection, Exception original) {
        try { connection.rollback(); } catch (SQLException rollbackError) { original.addSuppressed(rollbackError); }
    }
}
