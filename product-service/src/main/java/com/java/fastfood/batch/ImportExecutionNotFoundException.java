package com.java.fastfood.batch;

public class ImportExecutionNotFoundException extends RuntimeException {
    public ImportExecutionNotFoundException(Long executionId) {
        super("Batch import execution not found: " + executionId);
    }
}