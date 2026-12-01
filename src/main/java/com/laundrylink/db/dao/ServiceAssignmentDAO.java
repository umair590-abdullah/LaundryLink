package com.laundrylink.db.dao;
import com.laundrylink.bl.model.AssignmentStatus;
import com.laundrylink.bl.model.ServiceAssignment;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class ServiceAssignmentDAO extends AbstractJdbcDao<ServiceAssignment> {
 @Override protected String tableName(){return "service_assignments";}
 @Override protected String entityName(){return "service assignment";}
 @Override protected LinkedHashMap<String,Object> values(ServiceAssignment a){return columns("assigned_date",a.getAssignedDate(),"assignment_status",a.getStatus().name(),"start_time",a.getStartTime(),"end_time",a.getEndTime(),"order_item_id",a.getOrderItemId(),"service_id",a.getServiceId(),"staff_id",a.getStaffId(),"equipment_id",a.getEquipmentId(),"queue_priority",a.getQueuePriority());}
 @Override protected ServiceAssignment mapRow(ResultSet r)throws SQLException{ServiceAssignment a=new ServiceAssignment(r.getInt("id"),date(r,"assigned_date"),AssignmentStatus.valueOf(r.getString("assignment_status").toUpperCase()),dateTime(r,"start_time"),dateTime(r,"end_time"),null,null,null,null,r.getInt("queue_priority"));a.setOrderItemId(r.getInt("order_item_id"));a.setServiceId(r.getInt("service_id"));a.setStaffId(r.getInt("staff_id"));a.setEquipmentId(nullableInt(r,"equipment_id"));return a;}
 public List<ServiceAssignment> findByStaffId(int staffId){return queryMany("SELECT * FROM service_assignments WHERE staff_id=? ORDER BY assigned_date,start_time",List.of(staffId));}
 public List<ServiceAssignment> findByOrderItemId(int itemId){return queryMany("SELECT * FROM service_assignments WHERE order_item_id=? ORDER BY assigned_date",List.of(itemId));}
}
