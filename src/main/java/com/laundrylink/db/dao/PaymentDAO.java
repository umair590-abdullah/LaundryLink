package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Payment;
import com.laundrylink.bl.model.PaymentMethod;
import com.laundrylink.bl.model.PaymentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
public class PaymentDAO extends AbstractJdbcDao<Payment> {
 @Override protected String tableName(){return "payments";}
 @Override protected String entityName(){return "payment";}
 @Override protected LinkedHashMap<String,Object> values(Payment p){return columns("order_id",p.getOrderId(),"customer_id",p.getCustomerId(),"amount",p.getAmount(),"payment_method",p.getPaymentMethod().name(),"payment_status",p.getPaymentStatus().getStorageValue(),"transaction_id",p.getTransactionId(),"payment_date",p.getPaymentDate());}
 @Override protected Payment mapRow(ResultSet r)throws SQLException{Payment p=new Payment(r.getInt("id"),r.getBigDecimal("amount"),PaymentMethod.valueOf(r.getString("payment_method")),PaymentStatus.valueOf(r.getString("payment_status").replace("PendingCash","PENDING_CASH").replace("RefundPending","REFUND_PENDING").toUpperCase()),r.getString("transaction_id"),dateTime(r,"payment_date"),null,null);p.setOrderId(r.getInt("order_id"));p.setCustomerId(r.getInt("customer_id"));return p;}
 public Optional<Payment> findByOrderId(int orderId){return queryOne("SELECT * FROM payments WHERE order_id=?",List.of(orderId));}
}
