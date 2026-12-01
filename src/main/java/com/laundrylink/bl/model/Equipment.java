package com.laundrylink.bl.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Equipment tracks bookings so it can prevent overlapping assignments (Information Expert). */
public class Equipment implements IdentifiedEntity {
    private int id;
    private String name;
    private String type;
    private String availabilityStatus;
    private String maintenanceStatus;
    private final List<ServiceAssignment> assignments = new ArrayList<>();

    public Equipment(int id, String name, String type, String availabilityStatus, String maintenanceStatus) {
        this.id = id; this.name = name; this.type = type; this.availabilityStatus = availabilityStatus; this.maintenanceStatus = maintenanceStatus;
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
    public String getMaintenanceStatus() { return maintenanceStatus; }
    public void setMaintenanceStatus(String maintenanceStatus) { this.maintenanceStatus = maintenanceStatus; }
    public void addAssignment(ServiceAssignment assignment) { if (assignment != null && !assignments.contains(assignment)) assignments.add(assignment); }
    public List<ServiceAssignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    public boolean checkAvailability() { return "Available".equalsIgnoreCase(availabilityStatus) && !"Maintenance".equalsIgnoreCase(maintenanceStatus); }
    public void updateMaintenanceStatus(String status) { maintenanceStatus = status; }
    public boolean isAvailableFor(LocalDateTime start, LocalDateTime end) {
        if (!checkAvailability() || start == null || end == null || !start.isBefore(end)) return false;
        return assignments.stream().noneMatch(a -> a.getStatus() != AssignmentStatus.CANCELLED
                && a.getStatus() != AssignmentStatus.COMPLETED
                && a.getStartTime() != null && a.getEndTime() != null
                && start.isBefore(a.getEndTime()) && end.isAfter(a.getStartTime()));
    }
}


