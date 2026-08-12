package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.enums.IngestionErrorType;

public class IngestionException extends RuntimeException {
    private final IngestionErrorType errorType;
    private final String errorCode;

    public IngestionException(IngestionErrorType errorType, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
        this.errorCode = errorCode;
    }

    public IngestionErrorType getErrorType() {
        return errorType;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
