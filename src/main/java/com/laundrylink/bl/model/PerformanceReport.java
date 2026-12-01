package com.laundrylink.bl.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Report request and output metadata; report generation is delegated to exporters. */
public class PerformanceReport implements IdentifiedEntity {
    private int id; private String reportType; private LocalDateTime startDate; private LocalDateTime endDate;
    private String fileFormat; private LocalDateTime generatedAt; private String fileLocation; private Admin administrator;
    private int adminId;
    private List<Map<String,Object>> rows = List.of();
    public PerformanceReport(int id, String reportType, LocalDateTime startDate, LocalDateTime endDate,
                             String fileFormat, LocalDateTime generatedAt, String fileLocation, Admin administrator) {
        this.id=id; this.reportType=reportType; this.startDate=startDate; this.endDate=endDate;
        this.fileFormat=fileFormat; this.generatedAt=generatedAt; this.fileLocation=fileLocation; this.administrator=administrator;
        this.adminId=administrator == null ? 0 : administrator.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType=reportType; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate=startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate=endDate; }
    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat=fileFormat; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt=generatedAt; }
    public String getFileLocation() { return fileLocation; }
    public void setFileLocation(String fileLocation) { this.fileLocation=fileLocation; }
    public Admin getAdministrator() { return administrator; }
    public void setAdministrator(Admin administrator) { this.administrator=administrator; }
    public int getAdminId() { return administrator == null ? adminId : administrator.getId(); }
    public void setAdminId(int adminId) { this.adminId=adminId; }
    public boolean hasValidDateRange() { return startDate != null && endDate != null && !endDate.isBefore(startDate); }
    public List<Map<String,Object>> getRows() { return rows; }
    public void setRows(List<Map<String,Object>> rows) { this.rows = rows == null ? List.of() : List.copyOf(rows); }
}
