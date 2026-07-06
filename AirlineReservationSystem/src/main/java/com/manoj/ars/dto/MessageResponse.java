package com.manoj.ars.dto;

public class MessageResponse {
    private String token;

    public MessageResponse(String token) {
        this.token = token;
    }

    public String getMessage() {
        return token;
    }

    public void setMessage(String token) {
        this.token = token;
    }
}
