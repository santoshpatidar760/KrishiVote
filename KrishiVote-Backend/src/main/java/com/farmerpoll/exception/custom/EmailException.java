package com.farmerpoll.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class EmailException extends RuntimeException {

    private final String recipient;
    private final String emailType;

    public EmailException(String message) {
        super(message);
        this.recipient = null;
        this.emailType = null;
    }

    public EmailException(String message, String recipient) {
        super(message);
        this.recipient = recipient;
        this.emailType = null;
    }

    public EmailException(String message, String recipient, String emailType) {
        super(message);
        this.recipient = recipient;
        this.emailType = emailType;
    }

    public EmailException(String message, Throwable cause) {
        super(message, cause);
        this.recipient = null;
        this.emailType = null;
    }

    public EmailException(String message, Throwable cause, String recipient, String emailType) {
        super(message, cause);
        this.recipient = recipient;
        this.emailType = emailType;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getEmailType() {
        return emailType;
    }
}
