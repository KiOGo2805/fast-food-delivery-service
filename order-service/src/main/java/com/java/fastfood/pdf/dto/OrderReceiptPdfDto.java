package com.java.fastfood.pdf.dto;

import java.util.List;

public record OrderReceiptPdfDto(
        int orderId,
        String documentNumber,
        String statusLabel,
        String customerName,
        String customerEmail,
        String deliveryAddress,
        String cutleryLabel,
        String createdAtFormatted,
        String printedAtFormatted,
        String timezone,
        List<OrderItemPrintDto> items,
        int totalItemsCount,
        String subtotalFormatted,
        boolean hasDiscount,
        String discountReason,
        String discountFormatted,
        String finalTotalFormatted
) {
}