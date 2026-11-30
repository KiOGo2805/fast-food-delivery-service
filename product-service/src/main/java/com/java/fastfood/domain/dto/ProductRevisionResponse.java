package com.java.fastfood.domain.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductRevisionResponse(
        int revisionNumber,
        String revisionType,
        String author,
        Instant changedAt,
        Integer productId,
        String name,
        String category,
        BigDecimal price,
        Integer stockQuantity,
        boolean active
) {
}