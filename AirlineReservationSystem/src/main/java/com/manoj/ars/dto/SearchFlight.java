package com.manoj.ars.dto;

import javax.validation.constraints.NotBlank;

import com.manoj.ars.entity.Status;

public class SearchFlight {
    @NotBlank(message = "Enter a Valid Source")
    private String source;
    @NotBlank(message = "Enter a Valid Destination")
    private String destination;
    private Status status;

    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }
    public String getSource() {
        return source;
    }
    public void setSource(String source) {
        this.source = source;
    }
    public String getDestination() {
        return destination;
    }
    public void setDestination(String destination) {
        this.destination = destination;
    }

}
