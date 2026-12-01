package com.laundrylink.bl.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Connects an order item, service, staff member and optional equipment. */
public class ServiceAssignment implements IdentifiedEntity {
    private int id;
    private LocalDate assignedDate;
    private AssignmentStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private OrderItem orderItem;
    private LaundryService service;
    private Staff staff;
    private Equipment equipment;
    private int queuePriority;
    private int orderItemId;
    private int serviceId;
    private int staffId;
    private Integer equipmentId;

    public ServiceAssignment(int id, LocalDate assignedDate, AssignmentStatus status, LocalDateTime startTime,
                             LocalDateTime endTime, OrderItem orderItem, LaundryService service,
                             Staff staff, Equipment equipment, int queuePriority) {
        this.id = id; this.assignedDate = assignedDate; this.status = status; this.startTime = startTime; this.endTime = endTime;
        this.orderItem = orderItem; this.service = service; this.staff = staff; this.equipment = equipment; this.queuePriority = queuePriority;
        this.orderItemId = orderItem == null ? 0 : orderItem.getId(); this.serviceId = service == null ? 0 : service.getId();
        this.staffId = staff == null ? 0 : staff.getId(); this.equipmentId = equipment == null ? null : equipment.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public LocalDate getAssignedDate() { return assignedDate; }
    public void setAssignedDate(LocalDate assignedDate) { this.assignedDate = assignedDate; }
    public AssignmentStatus getStatus() { return status; }
    public void setStatus(AssignmentStatus status) { this.status = status; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }
    public int getOrderItemId() { return orderItem == null ? orderItemId : orderItem.getId(); }
    public void setOrderItemId(int id) { this.orderItemId=id; }
    public LaundryService getService() { return service; }
    public void setService(LaundryService service) { this.service = service; }
    public int getServiceId() { return service == null ? serviceId : service.getId(); }
    public void setServiceId(int id) { this.serviceId=id; }
    public Staff getStaff() { return staff; }
    public void setStaff(Staff staff) { this.staff = staff; }
    public int getStaffId() { return staff == null ? staffId : staff.getId(); }
    public void setStaffId(int id) { this.staffId=id; }
    public Equipment getEquipment() { return equipment; }
    public void setEquipment(Equipment equipment) { this.equipment = equipment; }
    public Integer getEquipmentId() { return equipment == null ? equipmentId : equipment.getId(); }
    public void setEquipmentId(Integer id) { this.equipmentId=id; }
    public int getQueuePriority() { return queuePriority; }
    public void setQueuePriority(int queuePriority) { this.queuePriority = queuePriority; }
    public void markOnHold() { status = AssignmentStatus.ON_HOLD; }
    public void completeAssignment() { status = AssignmentStatus.COMPLETED; endTime = LocalDateTime.now(); }
}
