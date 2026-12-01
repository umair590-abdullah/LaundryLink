package com.laundrylink.db.dao;
import com.laundrylink.bl.model.LaundryService;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
public class LaundryServiceDAO extends AbstractJdbcDao<LaundryService> {
 @Override protected String tableName(){return "laundry_services";}
 @Override protected String entityName(){return "laundry service";}
 @Override protected LinkedHashMap<String,Object> values(LaundryService s){return columns("name",s.getName(),"description",s.getDescription(),"price_per_item",s.getPricePerItem(),"availability_status",s.getAvailabilityStatus());}
 @Override protected LaundryService mapRow(ResultSet r)throws SQLException{return new LaundryService(r.getInt("id"),r.getString("name"),r.getString("description"),r.getBigDecimal("price_per_item"),r.getString("availability_status"));}
 public java.util.List<LaundryService> findAvailable(){return queryMany("SELECT * FROM laundry_services WHERE availability_status = 'Available' ORDER BY name",java.util.List.of());}
}
