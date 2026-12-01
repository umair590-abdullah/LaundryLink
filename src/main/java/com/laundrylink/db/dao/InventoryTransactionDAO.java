package com.laundrylink.db.dao;
import com.laundrylink.bl.model.InventoryTransaction;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class InventoryTransactionDAO extends AbstractJdbcDao<InventoryTransaction> {
 @Override protected String tableName(){return "inventory_transactions";}
 @Override protected String entityName(){return "inventory transaction";}
 @Override protected LinkedHashMap<String,Object> values(InventoryTransaction t){return columns("inventory_item_id",t.getInventoryItemId(),"supplier_id",t.getSupplierId(),"authorized_by_admin_id",t.getAuthorizedByAdminId(),"transaction_type",t.getTransactionType(),"quantity_changed",t.getQuantityChanged(),"unit_cost",t.getUnitCost(),"transaction_date",t.getTransactionDate(),"notes",t.getNotes());}
 @Override protected InventoryTransaction mapRow(ResultSet r)throws SQLException{InventoryTransaction t=new InventoryTransaction(r.getInt("id"),r.getString("transaction_type"),r.getInt("quantity_changed"),r.getBigDecimal("unit_cost"),dateTime(r,"transaction_date"),r.getString("notes"),null,null,null);t.setInventoryItemId(r.getInt("inventory_item_id"));t.setSupplierId(nullableInt(r,"supplier_id"));t.setAuthorizedByAdminId(nullableInt(r,"authorized_by_admin_id"));return t;}
 public List<InventoryTransaction> findByInventoryItemId(int itemId){return queryMany("SELECT * FROM inventory_transactions WHERE inventory_item_id=? ORDER BY transaction_date DESC",List.of(itemId));}
}
