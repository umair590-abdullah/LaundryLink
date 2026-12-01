package com.laundrylink.db.dao;
import com.laundrylink.bl.model.OrderItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class OrderItemDAO extends AbstractJdbcDao<OrderItem> {
 @Override protected String tableName(){return "order_items";}
 @Override protected String entityName(){return "order item";}
 @Override protected LinkedHashMap<String,Object> values(OrderItem i){return columns("order_id",i.getOrderId(),"item_type",i.getItemType(),"quantity",i.getQuantity(),"special_instructions",i.getSpecialInstructions(),"unit_price",i.getUnitPrice(),"subtotal",i.calculateSubtotal(),"preferred_service_id",i.getPreferredServiceId());}
 @Override protected OrderItem mapRow(ResultSet r)throws SQLException{OrderItem i=new OrderItem(r.getInt("id"),null,r.getString("item_type"),r.getInt("quantity"),r.getString("special_instructions"),r.getBigDecimal("unit_price"),null);i.setOrderId(r.getInt("order_id"));i.setPreferredServiceId(nullableInt(r,"preferred_service_id"));return i;}
 public List<OrderItem> findByOrderId(int orderId){return queryMany("SELECT * FROM order_items WHERE order_id=? ORDER BY id",List.of(orderId));}
}
