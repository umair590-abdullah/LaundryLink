package com.laundrylink.bl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Supplier linked to inventory transactions. */
public class Supplier implements IdentifiedEntity {
    private int id; private String name; private String phone; private String email; private String address;
    private final List<InventoryTransaction> transactions = new ArrayList<>();
    public Supplier(int id, String name, String phone, String email, String address) { this.id=id; this.name=name; this.phone=phone; this.email=email; this.address=address; }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public String getName() { return name; }
    public void setName(String name) { this.name=name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone=phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email=email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address=address; }
    public void addTransaction(InventoryTransaction transaction) { if (transaction != null && !transactions.contains(transaction)) transactions.add(transaction); }
    public List<InventoryTransaction> getTransactions() { return Collections.unmodifiableList(transactions); }
}
