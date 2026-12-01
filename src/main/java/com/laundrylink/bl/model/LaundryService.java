package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;

/** Laundry service offered by the shop. */
public class LaundryService implements IdentifiedEntity {
    private int id;
    private String name;
    private String description;
    private BigDecimal pricePerItem;
    private String availabilityStatus;

    public LaundryService(int id, String name, String description, BigDecimal pricePerItem, String availabilityStatus) {
        this.id = id; setName(name); this.description = description; setPricePerItem(pricePerItem); this.availabilityStatus = availabilityStatus;
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { if (name == null || name.isBlank()) throw new ValidationException("Service name is required."); this.name = name.trim(); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPricePerItem() { return pricePerItem; }
    public void setPricePerItem(BigDecimal pricePerItem) { if (pricePerItem == null || pricePerItem.signum() < 0) throw new ValidationException("Service price cannot be negative."); this.pricePerItem = pricePerItem; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
    public boolean isAvailable() { return "Available".equalsIgnoreCase(availabilityStatus); }
    public boolean checkAvailability() { return isAvailable(); }
    public BigDecimal getServicePrice() { return pricePerItem; }
}
