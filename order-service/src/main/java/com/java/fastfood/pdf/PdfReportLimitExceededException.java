package com.java.fastfood.pdf;

public class PdfReportLimitExceededException extends RuntimeException {
    public PdfReportLimitExceededException(int actualCount, int maxAllowed) {
        super("PDF report cannot be generated: found " + actualCount
                + " records, which exceeds the configured limit of " + maxAllowed
                + ". Use CSV export (/api/admin/orders/export/csv) for large datasets.");
    }
}