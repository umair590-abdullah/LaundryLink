package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Inventory stock keeps its transaction history after the item is deactivated. */
public class InventoryItem implements IdentifiedEntity {
    private int id;
    private String itemName;
    private int quantityInStock;
    private String unit;
    private BigDecimal unitCost;
    private boolean active;
    private int orderThreshold;
    private final List<InventoryTransaction> transactions = new ArrayList<>();
    public InventoryItem(int id, String itemName, int quantityInStock, String unit, BigDecimal unitCost, boolean active, int orderThreshold) {
        this.id=id; setItemName(itemName); setQuantityInStock(quantityInStock); this.unit=unit; setUnitCost(unitCost); this.active=active; setOrderThreshold(orderThreshold);
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { if (itemName == null || itemName.isBlank()) throw new ValidationException("Inventory item name is required."); this.itemName=itemName.trim(); }
    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) { if (quantityInStock < 0) throw new ValidationException("Stock cannot be negative."); this.quantityInStock=quantityInStock; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit=unit; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { if (unitCost == null || unitCost.signum() < 0) throw new ValidationException("Unit cost cannot be negative."); this.unitCost=unitCost; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active=active; }
    public int getOrderThreshold() { return orderThreshold; }
    public void setOrderThreshold(int orderThreshold) { if (orderThreshold < 0) throw new ValidationException("Threshold cannot be negative."); this.orderThreshold=orderThreshold; }
    public List<InventoryTransaction> getTransactions() { return Collections.unmodifiableList(transactions); }
    /** Information Expert: this object owns both the balance and the reorder threshold. */
    public boolean isBelowThreshold() { return active && quantityInStock < orderThreshold; }
    public boolean checkStockLevel() { return isBelowThreshold(); }
    public void deactivateItem() { active=false; }
    /** Creator: a stock change creates its history record and adjusts the balance. */
    public InventoryTransaction recordStockChange(int quantityChange, BigDecimal transactionUnitCost,
                                                  Supplier supplier, Admin authorizedBy, String notes) {
        if (quantityChange == 0) throw new ValidationException("A stock change cannot be zero.");
        if (quantityInStock + quantityChange < 0) throw new ValidationException("Stock cannot become negative.");
        InventoryTransaction transaction = new InventoryTransaction(0, quantityChange > 0 ? "Stock received" : "Stock used",
                quantityChange, transactionUnitCost, java.time.LocalDateTime.now(), notes, this, supplier, authorizedBy);
        quantityInStock += quantityChange;
        transactions.add(transaction);
        return transaction;
    }
    public void attachLoadedTransaction(InventoryTransaction transaction) { if (transaction != null && !transactions.contains(transaction)) transactions.add(transaction); }
}
