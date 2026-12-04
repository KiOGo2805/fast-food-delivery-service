package com.java.fastfood.pdf.dto;

public record OrderItemPrintDto(
        int position,
        int productId,
        String productName,
        int quantity,
        String unitPriceFormatted,
        String lineTotalFormatted
) {
}