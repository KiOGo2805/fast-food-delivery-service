package com.java.fastfood.pdf.dto;

import java.util.List;

public record OrderInvoicePdfDto(
        int orderId,
        String invoiceNumber,
        String issueDateFormatted,
        String validUntilFormatted,
        String timezone,
        String supplierName,
        String supplierCode,
        String supplierIban,
        String customerName,
        String customerEmail,
        String deliveryAddress,
        List<OrderItemPrintDto> items,
        String subtotalFormatted,
        String discountFormatted,
        String netAmountFormatted,
        String vatAmountFormatted,
        String grossTotalFormatted
) {
}