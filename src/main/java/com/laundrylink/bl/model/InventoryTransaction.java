package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Stock change record shared with its inventory item, supplier and authorizing admin. */
public class InventoryTransaction implements IdentifiedEntity {
    private int id; private String transactionType; private int quantityChanged; private BigDecimal unitCost;
    private LocalDateTime transactionDate; private String notes; private InventoryItem inventoryItem;
    private Supplier supplier; private Admin authorizedBy;
    private int inventoryItemId; private Integer supplierId; private Integer authorizedByAdminId;
    public InventoryTransaction(int id, String transactionType, int quantityChanged, BigDecimal unitCost,
                                LocalDateTime transactionDate, String notes, InventoryItem inventoryItem,
                                Supplier supplier, Admin authorizedBy) {
        this.id=id; this.transactionType=transactionType; setQuantityChanged(quantityChanged); setUnitCost(unitCost);
        this.transactionDate=transactionDate; this.notes=notes; this.inventoryItem=inventoryItem; this.supplier=supplier; this.authorizedBy=authorizedBy;
        this.inventoryItemId=inventoryItem == null ? 0 : inventoryItem.getId();
        this.supplierId=supplier == null ? null : supplier.getId(); this.authorizedByAdminId=authorizedBy == null ? null : authorizedBy.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType=transactionType; }
    public int getQuantityChanged() { return quantityChanged; }
    public void setQuantityChanged(int quantityChanged) { if (quantityChanged == 0) throw new ValidationException("Quantity change cannot be zero."); this.quantityChanged=quantityChanged; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { if (unitCost == null || unitCost.signum() < 0) throw new ValidationException("Unit cost cannot be negative."); this.unitCost=unitCost; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate=transactionDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes=notes; }
    public InventoryItem getInventoryItem() { return inventoryItem; }
    public void setInventoryItem(InventoryItem inventoryItem) { this.inventoryItem=inventoryItem; }
    public int getInventoryItemId() { return inventoryItem == null ? inventoryItemId : inventoryItem.getId(); }
    public void setInventoryItemId(int id) { inventoryItemId=id; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier=supplier; }
    public Integer getSupplierId() { return supplier == null ? supplierId : supplier.getId(); }
    public void setSupplierId(Integer id) { supplierId=id; }
    public Admin getAuthorizedBy() { return authorizedBy; }
    public void setAuthorizedBy(Admin authorizedBy) { this.authorizedBy=authorizedBy; }
    public Integer getAuthorizedByAdminId() { return authorizedBy == null ? authorizedByAdminId : authorizedBy.getId(); }
    public void setAuthorizedByAdminId(Integer id) { authorizedByAdminId=id; }
    public boolean validateTransaction() { return transactionType != null && !transactionType.isBlank() && quantityChanged != 0 && unitCost.signum() >= 0; }
}
