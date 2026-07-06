package com.manoj.ars.exception;

public class InvalidRequestException extends RuntimeException {
    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private final String message;

    public InvalidRequestException(String message) {
        super();
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "InvalidRequestException{" + "message='" + message + '\'' + '}';
    }
}
