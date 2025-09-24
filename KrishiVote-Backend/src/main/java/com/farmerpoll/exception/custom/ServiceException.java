package com.farmerpoll.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class ServiceException extends RuntimeException {

    private final String serviceName;
    private final String operationType;

    public ServiceException(String message) {
        super(message);
        this.serviceName = null;
        this.operationType = null;
    }

    public ServiceException(String message, String serviceName, String operationType) {
        super(message);
        this.serviceName = serviceName;
        this.operationType = operationType;
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
        this.serviceName = null;
        this.operationType = null;
    }

    public ServiceException(String message, Throwable cause, String serviceName, String operationType) {
        super(message, cause);
        this.serviceName = serviceName;
        this.operationType = operationType;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getOperationType() {
        return operationType;
    }
}
