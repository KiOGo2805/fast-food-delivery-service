package com.java.fastfood.pdf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class OrderReceiptPdfDto {
    private final int orderId;
    private final String documentNumber;
    private final String statusLabel;
    private final String customerName;
    private final String customerEmail;
    private final String deliveryAddress;
    private final String cutleryLabel;
    private final String createdAtFormatted;
    private final String printedAtFormatted;
    private final String timezone;
    private final List<OrderItemPrintDto> items;
    private final int totalItemsCount;
    private final String subtotalFormatted;
    private final boolean hasDiscount;
    private final String discountReason;
    private final String discountFormatted;
    private final String finalTotalFormatted;
}