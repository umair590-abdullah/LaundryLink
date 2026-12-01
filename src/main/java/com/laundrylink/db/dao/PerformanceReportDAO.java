package com.laundrylink.db.dao;
import com.laundrylink.bl.model.PerformanceReport;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
public class PerformanceReportDAO extends AbstractJdbcDao<PerformanceReport> {
 @Override protected String tableName(){return "performance_reports";}
 @Override protected String entityName(){return "performance report";}
 @Override protected LinkedHashMap<String,Object> values(PerformanceReport p){return columns("admin_id",p.getAdminId(),"report_type",p.getReportType(),"start_date",p.getStartDate(),"end_date",p.getEndDate(),"file_format",p.getFileFormat(),"generated_at",p.getGeneratedAt(),"file_location",p.getFileLocation());}
 @Override protected PerformanceReport mapRow(ResultSet r)throws SQLException{PerformanceReport p=new PerformanceReport(r.getInt("id"),r.getString("report_type"),dateTime(r,"start_date"),dateTime(r,"end_date"),r.getString("file_format"),dateTime(r,"generated_at"),r.getString("file_location"),null);p.setAdminId(r.getInt("admin_id"));return p;}
 public List<PerformanceReport> findByAdminId(int adminId){return queryMany("SELECT * FROM performance_reports WHERE admin_id=? ORDER BY generated_at DESC",List.of(adminId));}
}
