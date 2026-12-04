package com.java.fastfood.pdf.dto;

import java.util.List;

public record AdminOrdersReportPdfDto(
        String reportTitle,
        String generatedAtFormatted,
        String timezone,
        int totalOrdersCount,
        int totalItemsSold,
        String grandTotalFormatted,
        List<AdminOrderSummaryPrintDto> orders
) {
}