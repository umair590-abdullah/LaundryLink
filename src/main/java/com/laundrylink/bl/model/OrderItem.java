package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A line in an order; the parent Order controls its creation and lifetime. */
public class OrderItem implements IdentifiedEntity {
    private int id;
    private final Order order;
    private String itemType;
    private int quantity;
    private String specialInstructions;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private LaundryService preferredService;
    private Integer preferredServiceId;
    private int orderId;
    private final List<ServiceAssignment> assignments = new ArrayList<>();

    public OrderItem(int id, Order order, String itemType, int quantity, String specialInstructions,
                     BigDecimal unitPrice, LaundryService preferredService) {
        this.id = id;
        this.order = order;
        this.orderId = order == null ? 0 : order.getId();
        setItemType(itemType);
        setQuantity(quantity);
        this.specialInstructions = specialInstructions == null ? "" : specialInstructions.trim();
        setUnitPrice(unitPrice);
        this.preferredService = preferredService;
        this.preferredServiceId = preferredService == null ? null : preferredService.getId();
        calculateSubtotal();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public Order getOrder() { return order; }
    public int getOrderId() { return order == null ? orderId : order.getId(); }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { if (itemType == null || itemType.isBlank()) throw new ValidationException("Item type is required."); this.itemType = itemType.trim(); }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { if (quantity <= 0) throw new ValidationException("Quantity must be at least one."); this.quantity = quantity; calculateSubtotal(); }
    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String instructions) { specialInstructions = instructions == null ? "" : instructions.trim(); }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { if (unitPrice == null || unitPrice.signum() < 0) throw new ValidationException("Unit price cannot be negative."); this.unitPrice = unitPrice; calculateSubtotal(); }
    public BigDecimal getSubtotal() { return subtotal; }
    public LaundryService getPreferredService() { return preferredService; }
    public void setPreferredService(LaundryService preferredService) { this.preferredService = preferredService; }
    public Integer getPreferredServiceId() { return preferredService == null ? preferredServiceId : preferredService.getId(); }
    public void setPreferredServiceId(Integer preferredServiceId) { this.preferredServiceId = preferredServiceId; }
    public void addAssignment(ServiceAssignment assignment) { if (assignment != null && !assignments.contains(assignment)) assignments.add(assignment); }
    public List<ServiceAssignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    /** Information Expert: quantity and unit price are local to this item. */
    public BigDecimal calculateSubtotal() {
        subtotal = unitPrice == null ? BigDecimal.ZERO : unitPrice.multiply(BigDecimal.valueOf(quantity));
        return subtotal;
    }
}
