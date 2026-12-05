package com.java.fastfood.pdf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class OrderInvoicePdfDto {
    private final int orderId;
    private final String invoiceNumber;
    private final String issueDateFormatted;
    private final String validUntilFormatted;
    private final String timezone;
    private final String supplierName;
    private final String supplierCode;
    private final String supplierIban;
    private final String customerName;
    private final String customerEmail;
    private final String deliveryAddress;
    private final List<OrderItemPrintDto> items;
    private final String subtotalFormatted;
    private final String discountFormatted;
    private final String netAmountFormatted;
    private final String vatAmountFormatted;
    private final String grossTotalFormatted;
}