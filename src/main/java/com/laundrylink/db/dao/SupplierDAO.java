package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Supplier;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
public class SupplierDAO extends AbstractJdbcDao<Supplier> {
 @Override protected String tableName(){return "suppliers";}
 @Override protected String entityName(){return "supplier";}
 @Override protected LinkedHashMap<String,Object> values(Supplier s){return columns("name",s.getName(),"phone",s.getPhone(),"email",s.getEmail(),"address",s.getAddress());}
 @Override protected Supplier mapRow(ResultSet r)throws SQLException{return new Supplier(r.getInt("id"),r.getString("name"),r.getString("phone"),r.getString("email"),r.getString("address"));}
}
