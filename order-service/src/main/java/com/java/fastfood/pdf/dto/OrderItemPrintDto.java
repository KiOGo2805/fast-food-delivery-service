package com.java.fastfood.pdf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderItemPrintDto {
    private final int position;
    private final int productId;
    private final String productName;
    private final int quantity;
    private final String unitPriceFormatted;
    private final String lineTotalFormatted;
}