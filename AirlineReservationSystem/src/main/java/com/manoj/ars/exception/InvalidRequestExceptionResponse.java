package com.manoj.ars.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class InvalidRequestExceptionResponse
{
    private int status;
    private String message;

    public InvalidRequestExceptionResponse(InvalidRequestException ex) {
        this.message = ex.getMessage();
    }

    public InvalidRequestExceptionResponse( String message) {
        this.message = message;
    }

    public InvalidRequestExceptionResponse(int status, String message) {
        super();
        this.status = status;
        this.message = message;
    }
}
