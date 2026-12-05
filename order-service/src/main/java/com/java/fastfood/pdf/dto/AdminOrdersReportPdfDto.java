package com.java.fastfood.pdf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AdminOrdersReportPdfDto {
    private final String reportTitle;
    private final String generatedAtFormatted;
    private final String timezone;
    private final int totalOrdersCount;
    private final int totalItemsSold;
    private final String grandTotalFormatted;
    private final List<AdminOrderSummaryPrintDto> orders;
}