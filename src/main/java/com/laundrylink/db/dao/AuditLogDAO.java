package com.laundrylink.db.dao;
import com.laundrylink.bl.model.AuditLog;
import com.laundrylink.bl.model.Role;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
public class AuditLogDAO extends AbstractJdbcDao<AuditLog> {
 private static final EnumMap<Role,Function<Integer,Map<String,Object>>> ACTOR_COLUMNS=new EnumMap<>(Role.class);
 static {
  ACTOR_COLUMNS.put(Role.ADMIN,id->Map.of("admin_id",id,"staff_id",nullValue(),"customer_id",nullValue()));
  ACTOR_COLUMNS.put(Role.STAFF,id->Map.of("admin_id",nullValue(),"staff_id",id,"customer_id",nullValue()));
  ACTOR_COLUMNS.put(Role.CUSTOMER,id->Map.of("admin_id",nullValue(),"staff_id",nullValue(),"customer_id",id));
 }
 private static Object nullValue(){return "__NULL__";}
 @Override protected String tableName(){return "audit_logs";}
 @Override protected String entityName(){return "audit log";}
 @Override protected LinkedHashMap<String,Object> values(AuditLog log){
  LinkedHashMap<String,Object> values=columns("action",log.getAction(),"entity_type",log.getEntityType(),"entity_id",log.getEntityId(),"timestamp",log.getTimestamp(),"details",log.getDetails(),"performed_by_user_id",log.getActorId(),"performed_by_role",log.getActorRole());
  Map<String,Object> actor=Optional.ofNullable(log.getActorRole()).map(Role::valueOf).map(role->ACTOR_COLUMNS.get(role).apply(log.getActorId())).orElseGet(()->columns("admin_id",null,"staff_id",null,"customer_id",null));
  actor.forEach((key,value)->values.put(key,"__NULL__".equals(value)?null:value));
  return values;
 }
 @Override protected AuditLog mapRow(ResultSet r)throws SQLException{AuditLog log=new AuditLog(r.getInt("id"),r.getString("action"),r.getString("entity_type"),r.getInt("entity_id"),dateTime(r,"timestamp"),r.getString("details"),null);log.setActorId(nullableInt(r,"performed_by_user_id"));log.setActorRole(r.getString("performed_by_role"));return log;}
 public java.util.List<AuditLog> findByEntity(String entityType,int entityId){return queryMany("SELECT * FROM audit_logs WHERE entity_type=? AND entity_id=? ORDER BY timestamp DESC",java.util.List.of(entityType,entityId));}
}
