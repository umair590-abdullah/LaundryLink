package com.laundrylink.bl.report;

import com.laundrylink.bl.model.PerformanceReport;
import java.nio.file.Path;

/** Placeholder for the teammate's Excel report implementation. */
public class ExcelExporter implements ReportExporter {
    @Override public void exportReport(PerformanceReport report, Path outputFile) {
        try (var workbook=new org.apache.poi.xssf.usermodel.XSSFWorkbook();var output=java.nio.file.Files.newOutputStream(outputFile)) {var sheet=workbook.createSheet("Report");var row=sheet.createRow(0);row.createCell(0).setCellValue(report.getReportType());if(!report.getRows().isEmpty()){var headers=new java.util.ArrayList<>(report.getRows().getFirst().keySet());row=sheet.createRow(1);for(int i=0;i<headers.size();i++)row.createCell(i).setCellValue(headers.get(i));int index=2;for(var data:report.getRows()){row=sheet.createRow(index++);for(int i=0;i<headers.size();i++)row.createCell(i).setCellValue(String.valueOf(data.get(headers.get(i))));}}workbook.write(output); }catch(java.io.IOException e){throw new IllegalStateException("Could not write Excel report: "+e.getMessage(),e);}
    }
}
