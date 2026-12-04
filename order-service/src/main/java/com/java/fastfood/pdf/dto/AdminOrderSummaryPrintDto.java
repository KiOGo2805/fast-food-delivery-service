package com.java.fastfood.pdf.dto;

public record AdminOrderSummaryPrintDto(
        int orderId,
        String createdAtFormatted,
        String customerName,
        String statusLabel,
        int itemsCount,
        String deliveryAddress,
        String totalAmountFormatted
) {
}