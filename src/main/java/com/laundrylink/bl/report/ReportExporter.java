package com.laundrylink.bl.report;

import com.laundrylink.bl.model.PerformanceReport;
import java.nio.file.Path;

/** Protected Variations interface for PDF, CSV and spreadsheet reports. */
public interface ReportExporter {
    void exportReport(PerformanceReport report, Path outputFile);
}
