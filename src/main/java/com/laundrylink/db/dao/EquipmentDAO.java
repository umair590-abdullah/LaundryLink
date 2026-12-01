package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Equipment;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
public class EquipmentDAO extends AbstractJdbcDao<Equipment> {
 @Override protected String tableName(){return "equipment";}
 @Override protected String entityName(){return "equipment";}
 @Override protected LinkedHashMap<String,Object> values(Equipment e){return columns("name",e.getName(),"type",e.getType(),"availability_status",e.getAvailabilityStatus(),"maintenance_status",e.getMaintenanceStatus());}
 @Override protected Equipment mapRow(ResultSet r)throws SQLException{return new Equipment(r.getInt("id"),r.getString("name"),r.getString("type"),r.getString("availability_status"),r.getString("maintenance_status"));}
}
