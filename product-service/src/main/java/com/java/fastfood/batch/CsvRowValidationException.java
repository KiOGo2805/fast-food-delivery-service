package com.java.fastfood.batch;

import lombok.Getter;

@Getter
public class CsvRowValidationException extends RuntimeException {

    private final int lineNumber;

    public CsvRowValidationException(int lineNumber, String reason) {
        super("Line " + lineNumber + ": " + reason);
        this.lineNumber = lineNumber;
    }
}