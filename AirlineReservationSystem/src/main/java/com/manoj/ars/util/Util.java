package com.manoj.ars.util;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.manoj.ars.entity.Flight;
import com.manoj.ars.entity.Status;

public class Util {

    public static boolean validateFlight(Flight flight) throws IllegalArgumentException
    {
        if(flight == null) throw new NullPointerException("NULL flight.");
        if(flight.getFlightCode() == null || flight.getFlightCode().trim().isEmpty() || flight.getFlightCode().trim().length() < 1)
            throw new IllegalArgumentException("Invalid flight code provided.");
        if(hasSourceAndDestinationSame(flight.getSource(), flight.getDestination())) throw new IllegalArgumentException("Source and Destination are same.");
        if(!isArrivalAfterDeparture(flight.getDepartureDateTime(), flight.getArrivalDateTime()))
            throw new IllegalArgumentException("Arrival time is same or before departure time.");
        if(LocalDateTime.now().isAfter(flight.getDepartureDateTime())) {
            throw new IllegalArgumentException("Flight Scheduled Time is Before Present Time");}

        if(flight.getPrice() == null || flight.getPrice() <= 0)  throw new IllegalArgumentException("Invalid Flight Price");
        if(flight.getCapacity() == null || flight.getCapacity() <= 0) throw new IllegalArgumentException("Invalid flight capacity.");
        if(flight.getAvailableSeat() <= 0) throw new IllegalArgumentException("New Flight Available Seats Cannot Be less than or equal to 0");
        Util.validateNumber(flight.getPrice());
        return true;

    }

    public static Status validateFlightStatus(String status) throws IllegalArgumentException
    {
        if(status.trim().equalsIgnoreCase(Status.ON_TIME.toString()))
            return Status.ON_TIME;
        else if(status.trim().equalsIgnoreCase(Status.CANCELLED.toString()))
            return Status.CANCELLED;
        else throw new IllegalArgumentException("Invalid status provided. status=ON_TIME or CANCELLED");
    }

    public static boolean hasSourceAndDestinationSame(String source, String destination)
    {
        return source.trim().equalsIgnoreCase(destination.trim());

    }

    public static boolean isArrivalAfterDeparture(LocalDateTime departureDateTime, LocalDateTime arrivalDateTime)
    {
        return arrivalDateTime.isAfter(departureDateTime);
    }

    public static boolean validateNumber(Float number) throws IllegalArgumentException
    {
        if(number >= 0.0) return true;
        else throw new IllegalArgumentException("Invalid number provided.");
    }
    public static boolean validatePassportNumber(String str) throws IllegalArgumentException
    {
        // Regex to check valid.
        // passport number of India
        String regex = "^(?!(0))[a-zA-Z0-9]{6,9}$";

        // Compile the ReGex
        Pattern p = Pattern.compile(regex);

        // If the string is empty
        // return false
        if (str == null) {
            return false;
        }

        // Find match between given string
        // and regular expression
        // using Pattern.matcher()
        Matcher m = p.matcher(str);

        // Return if the string
        // matched the ReGex
        return m.matches();

    }
    public static boolean validateEmailId(String str) throws IllegalArgumentException
    {
        // Regex to check Email.
        String regex = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";

        // Compile the ReGex
        Pattern p = Pattern.compile(regex);

        // If the string is empty
        // return false
        if (str == null) {
            return false;
        }

        // Find match between given string
        // and regular expression
        // using Pattern.matcher()
        Matcher m = p.matcher(str);

        // Return if the string
        // matched the ReGex
        return m.matches();

    }
}

