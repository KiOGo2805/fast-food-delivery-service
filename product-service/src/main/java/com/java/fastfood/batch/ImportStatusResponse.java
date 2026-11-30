package com.java.fastfood.batch;

import java.time.LocalDateTime;

public record ImportStatusResponse(
        Long executionId,
        String jobName,
        String status,
        String exitCode,
        LocalDateTime startTime,
        LocalDateTime endTime,
        long read,
        long write,
        long filter,
        long skip,
        long readSkip,
        long processSkip,
        long writeSkip
) {
}