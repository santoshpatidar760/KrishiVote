package com.farmerpoll.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.Map;
import java.util.List;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {

    private Map<String, String> validationErrors;
    private List<String> globalErrors;

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Map<String, String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

    public ValidationException(String message, List<String> globalErrors) {
        super(message);
        this.globalErrors = globalErrors;
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public List<String> getGlobalErrors() {
        return globalErrors;
    }
}
