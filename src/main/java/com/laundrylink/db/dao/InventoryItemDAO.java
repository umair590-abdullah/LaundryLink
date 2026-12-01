package com.laundrylink.db.dao;
import com.laundrylink.bl.model.InventoryItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class InventoryItemDAO extends AbstractJdbcDao<InventoryItem> {
 @Override protected String tableName(){return "inventory_items";}
 @Override protected String entityName(){return "inventory item";}
 @Override protected LinkedHashMap<String,Object> values(InventoryItem i){return columns("item_name",i.getItemName(),"quantity_in_stock",i.getQuantityInStock(),"unit",i.getUnit(),"unit_cost",i.getUnitCost(),"is_active",i.isActive(),"order_threshold",i.getOrderThreshold());}
 @Override protected InventoryItem mapRow(ResultSet r)throws SQLException{return new InventoryItem(r.getInt("id"),r.getString("item_name"),r.getInt("quantity_in_stock"),r.getString("unit"),r.getBigDecimal("unit_cost"),r.getBoolean("is_active"),r.getInt("order_threshold"));}
 public List<InventoryItem> findBelowThreshold(){return queryMany("SELECT * FROM inventory_items WHERE is_active = TRUE AND quantity_in_stock < order_threshold ORDER BY item_name",List.of());}
}
