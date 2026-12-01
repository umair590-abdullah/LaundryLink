package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Refund;
import com.laundrylink.bl.model.RefundStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class RefundDAO extends AbstractJdbcDao<Refund> {
 @Override protected String tableName(){return "refunds";}
 @Override protected String entityName(){return "refund";}
 @Override protected LinkedHashMap<String,Object> values(Refund r){return columns("payment_id",r.getPaymentId(),"amount",r.getAmount(),"refund_status",r.getStatus().name(),"refund_date",r.getRefundDate(),"reason",r.getReason(),"payment_method",r.getPaymentMethod());}
 @Override protected Refund mapRow(ResultSet r)throws SQLException{Refund value=new Refund(r.getInt("id"),r.getBigDecimal("amount"),RefundStatus.valueOf(r.getString("refund_status").toUpperCase()),dateTime(r,"refund_date"),r.getString("reason"),null,r.getString("payment_method"));value.setPaymentId(r.getInt("payment_id"));return value;}
 public List<Refund> findByPaymentId(int paymentId){return queryMany("SELECT * FROM refunds WHERE payment_id=? ORDER BY id",List.of(paymentId));}
}
