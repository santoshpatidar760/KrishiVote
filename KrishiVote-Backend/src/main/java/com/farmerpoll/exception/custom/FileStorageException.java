package com.farmerpoll.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class FileStorageException extends RuntimeException {

    private final String fileName;
    private final String operationType;

    public FileStorageException(String message) {
        super(message);
        this.fileName = null;
        this.operationType = null;
    }

    public FileStorageException(String message, String fileName) {
        super(message);
        this.fileName = fileName;
        this.operationType = null;
    }

    public FileStorageException(String message, String fileName, String operationType) {
        super(message);
        this.fileName = fileName;
        this.operationType = operationType;
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
        this.fileName = null;
        this.operationType = null;
    }

    public FileStorageException(String message, Throwable cause, String fileName) {
        super(message, cause);
        this.fileName = fileName;
        this.operationType = null;
    }

    public String getFileName() {
        return fileName;
    }

    public String getOperationType() {
        return operationType;
    }
}
