package com.laundrylink.bl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Business owner/admin account and its managed records. */
public class Admin extends User {
    private String roleName;
    private final List<InventoryItem> inventoryItems = new ArrayList<>();
    private final List<InventoryTransaction> authorizedTransactions = new ArrayList<>();
    private final List<PerformanceReport> reports = new ArrayList<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();

    public Admin(int id, String name, String phone, String email, String passwordHash, String passwordSalt, String roleName) {
        super(id, name, phone, email, passwordHash, passwordSalt);
        this.roleName = roleName;
    }
    @Override public Role getRole() { return Role.ADMIN; }
    @Override public boolean isAllowedToLogin() { return true; }
    @Override public String getLoginBlockedMessage() { return "This administrator account is not available."; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public void addInventoryItem(InventoryItem item) { if (item != null && !inventoryItems.contains(item)) inventoryItems.add(item); }
    public void addAuthorizedTransaction(InventoryTransaction transaction) { if (transaction != null && !authorizedTransactions.contains(transaction)) authorizedTransactions.add(transaction); }
    public void addReport(PerformanceReport report) { if (report != null && !reports.contains(report)) reports.add(report); }
    public void addAuditLog(AuditLog log) { if (log != null && !auditLogs.contains(log)) auditLogs.add(log); }
    public List<InventoryItem> getInventoryItems() { return Collections.unmodifiableList(inventoryItems); }
    public List<InventoryTransaction> getAuthorizedTransactions() { return Collections.unmodifiableList(authorizedTransactions); }
    public List<PerformanceReport> getReports() { return Collections.unmodifiableList(reports); }
    public List<AuditLog> getAuditLogs() { return Collections.unmodifiableList(auditLogs); }
}
