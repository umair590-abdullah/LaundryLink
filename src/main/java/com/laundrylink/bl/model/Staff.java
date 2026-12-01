package com.laundrylink.bl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Staff account plus its assigned orders and service assignments. */
public class Staff extends User {
    private String roleName;
    private String employmentStatus;
    private final List<ServiceAssignment> assignments = new ArrayList<>();
    private final List<Order> assignedOrders = new ArrayList<>();

    public Staff(int id, String name, String phone, String email, String passwordHash, String passwordSalt,
                 String roleName, String employmentStatus) {
        super(id, name, phone, email, passwordHash, passwordSalt);
        this.roleName = roleName;
        this.employmentStatus = employmentStatus;
    }
    @Override public Role getRole() { return Role.STAFF; }
    @Override public boolean isAllowedToLogin() { return canLogIn(); }
    @Override public String getLoginBlockedMessage() { return "This staff account is not active."; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }
    public boolean canLogIn() { return "Active".equalsIgnoreCase(employmentStatus); }
    public void addAssignment(ServiceAssignment assignment) { if (assignment != null && !assignments.contains(assignment)) assignments.add(assignment); }
    public void addAssignedOrder(Order order) { if (order != null && !assignedOrders.contains(order)) assignedOrders.add(order); }
    public List<ServiceAssignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    public List<Order> getAssignedOrders() { return Collections.unmodifiableList(assignedOrders); }
}
