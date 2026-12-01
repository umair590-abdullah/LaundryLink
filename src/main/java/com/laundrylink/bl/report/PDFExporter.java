package com.laundrylink.bl.report;

import com.laundrylink.bl.model.PerformanceReport;
import java.nio.file.Path;

/** Placeholder for the teammate's PDF report implementation. */
public class PDFExporter implements ReportExporter {
    @Override public void exportReport(PerformanceReport report, Path outputFile) {
        try(var output=java.nio.file.Files.newOutputStream(outputFile)){var document=new org.openpdf.text.Document();org.openpdf.text.pdf.PdfWriter.getInstance(document,output);document.open();document.add(new org.openpdf.text.Paragraph(report.getReportType()));document.add(new org.openpdf.text.Paragraph("From "+report.getStartDate()+" to "+report.getEndDate()));for(var row:report.getRows())document.add(new org.openpdf.text.Paragraph(row.toString()));document.close();}catch(Exception e){throw new IllegalStateException("Could not write PDF report: "+e.getMessage(),e);}
    }
}
