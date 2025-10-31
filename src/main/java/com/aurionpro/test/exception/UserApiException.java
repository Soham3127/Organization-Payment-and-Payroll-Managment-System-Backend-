package com.aurionpro.test.exception;


import org.springframework.http.HttpStatus;

public class UserApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private HttpStatus status;
    private String message;

    public UserApiException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
        this.message = message;
    }

    public UserApiException(HttpStatus status, String message) {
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
