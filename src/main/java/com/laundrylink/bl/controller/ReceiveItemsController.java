package com.laundrylink.bl.controller;

import com.laundrylink.bl.model.*;
import com.laundrylink.db.dao.StaffUseCaseDAO;
import java.util.*;
import java.math.BigDecimal;

/** GRASP Controller for checking in a customer's laundry. */
public class ReceiveItemsController {
    private final StaffUseCaseDAO dao=new StaffUseCaseDAO();
    private Staff staff(){User u=AppSession.getInstance().getCurrentUser();if(u==null||u.getRole()!=Role.STAFF)throw new SecurityException("Sign in with a staff account to receive items.");return (Staff)u;}
    public List<Map<String,Object>> listPending(String search){staff();return dao.pending(search==null?"":search.trim());}
    public List<Map<String,Object>> items(int id){staff();return dao.items(id);}
    public String lock(int id){return dao.lock(id,staff().getId());}
    public BigDecimal reviewCounts(int id,Map<Integer,Integer> quantities,boolean approve){staff();Order saved=new com.laundrylink.db.dao.OrderDAO().findById(id).orElseThrow(()->new IllegalArgumentException("Order not found."));Order revised=new Order(saved.getId(),null,saved.getDate(),saved.getOrderStatus(),saved.getPaymentStatus(),saved.getTotalAmount(),saved.getReceivedDate(),saved.getCompletedDate(),saved.getLastUpdated(),saved.getTargetCompletionTime(),saved.getCancellationDate(),saved.isLocked(),saved.getLockedByStaffId(),saved.getPriority());for(OrderItem item:new com.laundrylink.db.dao.OrderItemDAO().findByOrderId(id))revised.addItem(item.getItemType(),quantities.getOrDefault(item.getId(),item.getQuantity()),item.getSpecialInstructions(),item.getUnitPrice(),item.getPreferredService());BigDecimal bill=revised.calculateTotal();dao.confirmReception(id,staff().getId(),quantities,approve);return bill;}
    public void confirmReception(int id){staff();dao.receive(id,staff().getId());notifyCustomer(id,OrderStatus.RECEIVED);}
    private void notifyCustomer(int id,OrderStatus status){var owner=new com.laundrylink.db.dao.OrderDAO().findById(id).orElse(null);if(owner!=null){var customer=new com.laundrylink.db.dao.CustomerDAO().findById(owner.getCustomerId()).orElse(null);if(customer!=null)new com.laundrylink.bl.notification.EmailNotification().sendStatusUpdate(customer,status);}}
    public void release(int id){dao.release(id,staff().getId());}
}
