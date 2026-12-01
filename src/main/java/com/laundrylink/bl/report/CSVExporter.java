package com.laundrylink.bl.report;

import com.laundrylink.bl.model.PerformanceReport;
import java.nio.file.Path;

/** Placeholder for the teammate's CSV report implementation. */
public class CSVExporter implements ReportExporter {
    @Override public void exportReport(PerformanceReport report, Path outputFile) {
        try (var writer = java.nio.file.Files.newBufferedWriter(outputFile)) {
            writer.write("Report,"+quote(report.getReportType()));writer.newLine();
            if (!report.getRows().isEmpty()) { var headers=report.getRows().getFirst().keySet();writer.write(String.join(",",headers));writer.newLine();for(var row:report.getRows()){writer.write(String.join(",",headers.stream().map(h->quote(String.valueOf(row.get(h)))).toList()));writer.newLine();} }
        } catch (java.io.IOException e) { throw new IllegalStateException("Could not write CSV report: "+e.getMessage(),e); }
    }
    private String quote(String text){return "\""+text.replace("\"","\"\"")+"\"";}
}
