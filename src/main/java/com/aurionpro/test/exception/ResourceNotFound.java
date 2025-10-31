package com.aurionpro.test.exception;


import org.springframework.http.HttpStatus;

public class ResourceNotFound extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private HttpStatus status;
    private String message;

    public ResourceNotFound(String message) {
        super(message);
        this.status = HttpStatus.NOT_FOUND;
        this.message = message;
    }

    public ResourceNotFound(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
