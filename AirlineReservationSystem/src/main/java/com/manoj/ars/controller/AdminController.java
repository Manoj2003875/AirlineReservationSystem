package com.manoj.ars.controller;


import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import javax.validation.Valid;

import com.manoj.ars.repository.PassengerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.manoj.ars.entity.Flight;
import com.manoj.ars.entity.Reservation;
import com.manoj.ars.entity.Status;
import com.manoj.ars.exception.InvalidRequestExceptionResponse;
import com.manoj.ars.repository.FlightRepository;
import com.manoj.ars.repository.ReservationRepository;
import com.manoj.ars.util.Util;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    FlightRepository flightRepo;

    @Autowired
    PassengerRepository passengerRepo;

    @Autowired
    ReservationRepository reservationRepo;

    //This method to show all flights
    @GetMapping(value = "/flights")
    public ResponseEntity<List<Flight>> getAllFlights()
    {
        List<Flight> flights = flightRepo.findAll();
        return new ResponseEntity<>(flights, HttpStatus.OK);
    }

    /*This method to add new flight if flight is already present
     *  then will it throw an exception and if any flight details are
     *   not valid then also it will throw an exception
     */
    @PostMapping( value = "/flight/add")
    public ResponseEntity<Object> addNewFlight(@Valid @RequestBody Flight flight) {
        try {
            Util.validateFlight(flight);
        }
        catch (IllegalArgumentException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse( ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        flight.setStatus(Status.ON_TIME);
        Flight addedFlight=flightRepo.save(flight);

        return new ResponseEntity<>(addedFlight, HttpStatus.OK);
    }

    /* This method used to get all the reservations in a particular flight
     *  by entering particular flightId */
    @GetMapping(value = "/reservation/flight/{flightId}")
    public ResponseEntity<List<Reservation>> getAllResaervationsByFlight(@PathVariable Integer flightId)
    {
        try
        {
            List<Reservation> reservations =reservationRepo.findByFlightFlightId(flightId);
            return new ResponseEntity<>(reservations, HttpStatus.OK) ;
        }
        catch (IllegalArgumentException ex)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    /*This method to cancel a flight if flight id not present then it will throw an exception
     * Once the flight is cancelled then user cannot book the ticket*/
    @PutMapping(value = "/flight/cancel/{flightId}")
    public ResponseEntity<Flight> cancelFlightById(@PathVariable Integer flightId)
    {
        Optional<Flight> optionalFlight = flightRepo.findById(flightId);
        if(!optionalFlight.isPresent())
            throw new NoSuchElementException("Flight not exists with id="+flightId);

        Flight flight = optionalFlight.get();
        flight.setStatus(Status.CANCELLED);
        flightRepo.save(flight);

        return new ResponseEntity<>(flight, HttpStatus.OK) ;
    }
}
