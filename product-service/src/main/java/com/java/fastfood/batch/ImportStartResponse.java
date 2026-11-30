package com.java.fastfood.batch;

public record ImportStartResponse(
        Long executionId,
        String status,
        String fileName,
        String fileHash,
        boolean forced
) {
}