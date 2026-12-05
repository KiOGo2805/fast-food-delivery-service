package com.java.fastfood.pdf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AdminOrderSummaryPrintDto {
    private final int orderId;
    private final String createdAtFormatted;
    private final String customerName;
    private final String statusLabel;
    private final int itemsCount;
    private final String deliveryAddress;
    private final String totalAmountFormatted;
}