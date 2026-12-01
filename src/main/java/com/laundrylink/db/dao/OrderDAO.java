package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderStatus;
import com.laundrylink.bl.model.PaymentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class OrderDAO extends AbstractJdbcDao<Order> {
 @Override protected String tableName(){return "orders";}
 @Override protected String entityName(){return "order";}
 @Override protected LinkedHashMap<String,Object> values(Order o){return columns("customer_id",o.getCustomerId(),"order_date",o.getDate(),"order_status",o.getOrderStatus().getLabel(),"payment_status",o.getPaymentStatus().getStorageValue(),"total_amount",o.getTotalAmount(),"received_date",o.getReceivedDate(),"completed_date",o.getCompletedDate(),"last_updated",o.getLastUpdated(),"target_completion_time",o.getTargetCompletionTime(),"cancellation_date",o.getCancellationDate(),"is_locked",o.isLocked(),"locked_by_staff_id",o.getLockedByStaffId(),"priority",o.getPriority());}
 @Override protected Order mapRow(ResultSet r)throws SQLException{
  Order o=new Order(r.getInt("id"),null,dateTime(r,"order_date"),OrderStatus.valueOf(r.getString("order_status").toUpperCase()),PaymentStatus.valueOf(r.getString("payment_status").replace("PendingCash","PENDING_CASH").replace("RefundPending","REFUND_PENDING").toUpperCase()),r.getBigDecimal("total_amount"),dateTime(r,"received_date"),dateTime(r,"completed_date"),dateTime(r,"last_updated"),dateTime(r,"target_completion_time"),dateTime(r,"cancellation_date"),r.getBoolean("is_locked"),nullableInt(r,"locked_by_staff_id"),r.getInt("priority"));
  o.setCustomerId(r.getInt("customer_id")); return o;
 }
 public List<Order> findByStatus(OrderStatus status){return queryMany("SELECT * FROM orders WHERE order_status=? ORDER BY order_date",List.of(status.getLabel()));}
 public List<Order> findByCustomerId(int customerId){return queryMany("SELECT * FROM orders WHERE customer_id=? ORDER BY order_date DESC",List.of(customerId));}
 public List<Order> findByCustomerIdAndStatus(int customerId,OrderStatus status){return queryMany("SELECT * FROM orders WHERE customer_id=? AND order_status=? ORDER BY order_date",List.of(customerId,status.getLabel()));}
 public List<Order> findBySearch(String query){String term="%"+query.trim()+"%";return queryMany("SELECT o.* FROM orders o JOIN customers c ON c.id=o.customer_id WHERE CAST(o.id AS CHAR) LIKE ? OR c.name LIKE ? OR c.email LIKE ? ORDER BY o.order_date",List.of(term,term,term));}
 public List<Order> findToday(){return queryMany("SELECT * FROM orders WHERE DATE(order_date)=CURRENT_DATE ORDER BY order_date",List.of());}
 public java.util.Optional<Order> findByDisplayId(String displayId){String value=displayId==null?"":displayId.trim().replaceFirst("(?i)^LL-","");try{return findById(Integer.parseInt(value));}catch(NumberFormatException ex){return java.util.Optional.empty();}}
 public boolean acquireLock(int orderId,int staffId){return executeUpdate("UPDATE orders SET is_locked=TRUE,locked_by_staff_id=? WHERE id=? AND (is_locked=FALSE OR locked_by_staff_id=?)",List.of(staffId,orderId,staffId))>0;}
 public void releaseLock(int orderId,int staffId){executeUpdate("UPDATE orders SET is_locked=FALSE,locked_by_staff_id=NULL WHERE id=? AND locked_by_staff_id=?",List.of(orderId,staffId));}
}
