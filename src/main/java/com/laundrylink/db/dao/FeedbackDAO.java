package com.laundrylink.db.dao;
import com.laundrylink.bl.model.Feedback;
import com.laundrylink.bl.model.Reaction;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
public class FeedbackDAO extends AbstractJdbcDao<Feedback> {
 @Override protected String tableName(){return "feedback";}
 @Override protected String entityName(){return "feedback";}
 @Override protected LinkedHashMap<String,Object> values(Feedback f){return columns("customer_id",f.getCustomerId(),"order_id",f.getOrderId(),"reaction",f.getReaction().name(),"comments",f.getComments(),"submission_date",f.getSubmissionDate());}
 @Override protected Feedback mapRow(ResultSet r)throws SQLException{Feedback f=new Feedback(r.getInt("id"),Reaction.valueOf(r.getString("reaction")),r.getString("comments"),dateTime(r,"submission_date"),null,null);f.setCustomerId(r.getInt("customer_id"));f.setOrderId(r.getInt("order_id"));return f;}
 public Optional<Feedback> findByOrderId(int orderId){return queryOne("SELECT * FROM feedback WHERE order_id=?",List.of(orderId));}
 public List<Feedback> findByCustomerId(int customerId){return queryMany("SELECT * FROM feedback WHERE customer_id=? ORDER BY submission_date DESC",List.of(customerId));}
}
