package com.manoj.ars.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.manoj.ars.entity.Passenger;
import com.manoj.ars.entity.Payment;
import com.manoj.ars.entity.Reservation;

import com.manoj.ars.entity.Status;
import com.manoj.ars.entity.User;
import com.manoj.ars.entity.Flight;
import com.manoj.ars.exception.InvalidRequestException;
import com.manoj.ars.exception.InvalidRequestExceptionResponse;
import com.manoj.ars.dto.MessageResponse;
import com.manoj.ars.dto.SearchFlight;
import com.manoj.ars.repository.FlightRepository;
import com.manoj.ars.repository.PassengerRepository;
import com.manoj.ars.repository.PaymentRepository;
import com.manoj.ars.repository.ReservationRepository;
import com.manoj.ars.repository.UserRepository;
import com.manoj.ars.services.ReservationService;
import com.manoj.ars.util.Util;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import javax.validation.Valid;
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    PassengerRepository passengerRepo;

    @Autowired
    FlightRepository flightRepo;

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepo;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    UserRepository userRepo;


    /*This method To add Passenger Details Including address
     * checks for passenger already present
     * and adding foreign key userId to passenger
     * If passenger Already exist with passport number it throws error
     */
    @PostMapping("/passenger/add/{userId}")
    public EntityModel<Object> addNewPassenger(@PathVariable int userId ,@Valid  @RequestBody Passenger passenger){
        if(!Util.validatePassportNumber(passenger.getPassportNumber())) {
            throw new InvalidRequestException("Invalid PassportNumber Provided");

        }
        Optional<User> optional = userRepo.findById(userId);

        try {

            String pn = passenger.getPassportNumber();
            if(!Util.validatePassportNumber(pn)) {
                throw new IllegalArgumentException("Invalid Passport Number provided: "+pn);
            }
            Passenger optionalPassenger  = passengerRepo.findPassengerByPassportNumber(pn);
            if(optionalPassenger!=null) {
                throw new NoSuchElementException("Passenger already exists with Passport Number: "+pn);
            }

            if (optional.isPresent()) {
                User user  = optional.get();

                passenger.setUser(user);}


            Passenger passengerObj=passengerRepo.save(passenger);

            EntityModel<Object> entityModel= EntityModel.of(passengerObj);
            Passenger updatePassenger = null;
            Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).updatePassenger(updatePassenger, passenger.getPassengerId())).withRel("To Update Passenger Details");
            SearchFlight search = null;
            Link link3 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getFlightsBySourceAndDestination(passengerObj.getPassengerId(),search)).withRel("Search Flights By Source and Destination");
            Link link4 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getFlightsByStatus("ON_TIME")).withRel("Get All the ACTIVE Flights");

            entityModel.add(link1);
            entityModel.add(link3);
            entityModel.add(link4);
            return entityModel;}
        catch (NoSuchElementException |IllegalArgumentException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage());

            return EntityModel.of(response);
        }
    }



    /*This method To update Passenger Details Including address
     * checks for passenger already present
     * and setting foreign key userId to passenger
     * except passport number other things can be updated including
     */
    @PutMapping("/update/passenger/{passengerId}")
    public EntityModel<Passenger> updatePassenger(@Valid @RequestBody Passenger passenger ,@PathVariable int passengerId){


        Optional<Passenger> optionalPassenger = passengerRepo.findById(passengerId);
        if(!optionalPassenger.isPresent()) {
            throw new NoSuchElementException("Passenger not exist with id="+passengerId);
        }

        Passenger passengerObj = optionalPassenger.get();
        if(! passengerObj.getPassportNumber().equals(passenger.getPassportNumber())) {
            throw new NoSuchElementException("Passport Number Cannot be updated");

        }
        passenger.setUser(passengerObj.getUser());
        passengerRepo.save(passenger);

        EntityModel<Passenger> entityModel= EntityModel.of(passenger);
        SearchFlight search = null;
        Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                .getFlightsBySourceAndDestination(passenger.getPassengerId(),search)).withRel("Search Flight By Source ,Destination");
        Link link3 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getFlightsByStatus("ON_TIME")).withRel("Get All ACTIVE Flights");
        int flightId = 0;
        Link link4 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getFlightById( passenger.getPassengerId(),flightId)).withRel("Get Flight By Id");

        Link link6 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).findReservation(0)).withRel("Show All The Reservations");
        Link link7 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getAllReservationsByPassenger(passengerId)).withRel("Show All The Reservations By Passenger");

        entityModel.add(link6);
        entityModel.add(link7);
        entityModel.add(link2);
        entityModel.add(link3);
        entityModel.add(link4);

        return entityModel;

    }

    /*This method To search flight using source
     * and destination using a pojo class contains
     * string source and destination and returns list of flights*/
    @GetMapping("/flight/search/{passengerId}")
    public CollectionModel<Flight> getFlightsBySourceAndDestination(@PathVariable int passengerId,@RequestBody SearchFlight search) {
        if(search.getSource()==null || search.getDestination()==null) {
            throw new InvalidRequestException("Please Provide Both Source and Destination");

        }

        search.setStatus(Status.ON_TIME);
        List<Flight> flights =flightRepo.findBySourceAndDestinationAndStatus(search.getSource(), search.getDestination(),search.getStatus());
        if(flights==null) {
            throw new InvalidRequestException("No flights in between in  these two places");

        }
        CollectionModel<Flight> result = CollectionModel.of(flights);

        for (Flight flight : flights) {
            Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .getFlightById(passengerId,flight.getFlightId()))
                    .withRel("Check And Confirm The Flight");
            flight.add(link1);
        }

        return result;
    }



    /*This method To search flight using flightid and returns list of flights and has
     * the link to add the payment and complete reservation. And Throws error if flight not exist with id*/
    @GetMapping("/flight/{passengerId}/{flightId}")
    public EntityModel<Object> getFlightById(@PathVariable int passengerId,@PathVariable int flightId)
    {

        Optional<Flight> optionalFlight = flightRepo.findById(flightId);
        if(!optionalFlight.isPresent()) throw new NoSuchElementException("Flight not exists with id: "+flightId);

        Flight flight = optionalFlight.get();
        List<Reservation> reservations =reservationRepo.findByPassengerPassengerId(passengerId);

        if(reservations.stream().filter(reservation->(reservation.getFlight().getFlightId()==flightId)).count()>0) {
            throw new InvalidRequestException("You already booked a ticket in this flight Search for another flight");
        }

        if(flight.getAvailableSeat() <=0)
        {
            throw new InvalidRequestException("Flight already full with flightid: "+flightId);
        }
        try
        {
            EntityModel<Object> entityModel= EntityModel.of(flight);
            Payment payment = null;

            Optional<Passenger> optionalpassenger =passengerRepo.findById(passengerId);
            if(!optionalpassenger.isPresent()) {
                throw new NoSuchElementException("Passenger not exists with id="+passengerId);

            }

            Passenger passenger = optionalpassenger.get();
            Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .addNewReservation(passengerId,flightId,payment))
                    .withRel("Do the payment To Complete The Reservation In The Flight");
            entityModel.add(link1);

            Link link8 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .getFlightsBySourceAndDestination(passenger.getPassengerId(),null))
                    .withRel("Search Flights By Source and Destination");
            entityModel.add(link8);
            return entityModel;
        }
        catch (InvalidRequestException | NoSuchElementException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());

            return EntityModel.of(response);
        }
    }

    //This method To search flight using status and returns list of flights
    @GetMapping(value = "/flight/status/{status}")
    public ResponseEntity<List<Flight>> getFlightsByStatus(@PathVariable String status)
    {

        try
        {
            Status estatus = Util.validateFlightStatus(status);

            List<Flight> flights = flightRepo.findByStatus(estatus);
            return new ResponseEntity<>(flights, HttpStatus.OK);
        }
        catch (IllegalArgumentException ex)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage());
        }
    }

    /* This method returns the passenger details by using passport number of passenger
     * and contains link to update passenger details and search flight using status and flight id
     and also to get all the reservations made by passenger  and to delete the reservation by reservation id*/
    @GetMapping(value = "/passenger/{passportNumber}")
    public EntityModel<Passenger> getPassengerByPassportNumber(@PathVariable String passportNumber)
    {
        Passenger passenger = passengerRepo.findPassengerByPassportNumber(passportNumber);


        EntityModel<Passenger> entityModel= EntityModel.of(passenger);
        SearchFlight search = null;
        Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).
                getFlightsBySourceAndDestination(passenger.getPassengerId(),search)).withRel("Search Flight By Source and Destination");
        Link link3 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                .getFlightsByStatus("ONTIME")).withRel("Get All ACTIVE Flights");
        Link link5 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                .updatePassenger(passenger,passenger.getPassengerId())).withRel("update passenger");
        Link link7 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                .getAllReservationsByPassenger(passenger.getPassengerId())).withRel("Show All Reservations By Passenger Reservations");

        entityModel.add(link7);
        entityModel.add(link5);
        entityModel.add(link2);
        entityModel.add(link3);

        return entityModel;
    }


    /* This method used to get all the reservations made by passenger using passengerId */
    @GetMapping(value = "/reservation/passenger/{passengerId}")
    public CollectionModel<Reservation> getAllReservationsByPassenger(@PathVariable Integer passengerId)
    {
        List<Reservation> reservations =reservationRepo.findByPassengerPassengerId(passengerId);
        CollectionModel<Reservation> result = CollectionModel.of(reservations);

        for (Reservation reservation : reservations) {
            Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .deleteReservation(reservation.getReservationId()))
                    .withRel("Delete The Reservation");
            reservation.add(link1);
        }

        Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getFlightsBySourceAndDestination(passengerId,null))
                .withRel("Search Flight");
        result.add(link2);


        return result;

    }


    /* This method used to add new reservation  by completing payment and have to give the particular flight id in which user should
     * make the reservation.And has the links to get show the particular reservation details.
     * And to delete a reservation and to get all reservations by the passenger.*/

    @PostMapping(value = "/reservation/add/{passengerId}/{flightId}")
    public EntityModel<Object> addNewReservation(@PathVariable int passengerId,@PathVariable int flightId, @RequestBody Payment payment)
    {
        Optional<Passenger> optionalpassenger =passengerRepo.findById(passengerId);
        if(!optionalpassenger.isPresent()) {
            throw new NoSuchElementException("Passenger not exists with id="+passengerId);

        }

        Passenger passenger = optionalpassenger.get();
        try{

            Reservation reservation = reservationService.addingReservation(payment,passengerId,flightId) ;
            Link link = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .findReservation(reservation.getReservationId()))
                    .withRel("Show The present Reservation Details:");
            Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .getAllReservationsByPassenger(passengerId))
                    .withRel("Show All Reservations By Passenger ");
            Link link3 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .deleteReservation(reservation.getReservationId()))
                    .withRel("Delete present Reservation");

            EntityModel<Object> entityModel= EntityModel.of(new MessageResponse("Reservation is Successfull!!"
                    + "An Email has Been sent to "+passenger.getEmail()+" With an Attachment Containing Flight Ticket,"
                    + " Please carry the ticket to the airport"));

            Link link8 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                            .getFlightsBySourceAndDestination(passenger.getPassengerId(),null))
                    .withRel("Search Flight By Source and Destination");
            entityModel.add(link8);
            entityModel.add(link);
            entityModel.add(link2);
            entityModel.add(link3);
            return entityModel;
        }

        catch (IllegalArgumentException |InvalidRequestException | NoSuchElementException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse( HttpStatus.BAD_REQUEST.value(),ex.getMessage());
            return EntityModel.of(response);
        }
    }

    /*To get the reservation details by reservation id
     reservation id not present then it will throw an exception.*/
    @GetMapping(value = "/reservation/{reservationId}")
    public EntityModel<Object> findReservation(@PathVariable Integer reservationId)
    {
        try
        {
            Optional<Reservation> reservation = reservationRepo.findById(reservationId) ;
            if(!reservation.isPresent()) throw new NoSuchElementException("Reservation not exists with id="+reservationId);
            Reservation reservatio = reservation.get();
            SearchFlight search = null;
            EntityModel<Object> entityModel= EntityModel.of(reservatio);
            Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                    .getFlightsBySourceAndDestination(reservatio.getPassenger().getPassengerId(),search)).withRel("Search Flight By Source , Destination");

            Link link6 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).findReservation(0)).withRel("Show All Reservations");
            Link link7 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getAllReservationsByPassenger(reservatio.getPassenger().getPassengerId())).withRel("Show All Reservations By Passenger");
            Link link8 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).deleteReservation(0)).withRel("Delete the Reservation");

            entityModel.add(link6);
            entityModel.add(link7);
            entityModel.add(link8);

            entityModel.add(link2);

            return entityModel;

        }
        catch (NoSuchElementException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
            return EntityModel.of(response);
        }
    }

    /* To delete the particular reservation by reservation id .if
     *reservation id not present then it will throw an exception */
    @DeleteMapping(value = "/reservation/delete/{reservationId}")
    public EntityModel<Object> deleteReservation(@PathVariable Integer reservationId)
    {
        try
        {
            Optional<Reservation> reservation = reservationRepo.findById(reservationId) ;
            if(!reservation.isPresent()) throw new NoSuchElementException("Reservation not exists with id="+reservationId);
            Reservation reservatio = reservation.get();
            Flight flight = reservatio.getFlight();

            flight.setAvailableSeat(flight.getAvailableSeat() + 1);

            flightRepo.save(flight);

            reservationRepo.delete(reservatio);
            SearchFlight search = null;
            EntityModel<Object> entityModel= EntityModel.of(new MessageResponse("Reservation Deleted Successfully..."));
            Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass())
                    .getFlightsBySourceAndDestination(reservatio.getPassenger().getPassengerId(),search)).withRel("Search Flight By Source , Destination");

            Link link6 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).findReservation(0)).withRel("Show All Reservations");
            Link link7 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).getAllReservationsByPassenger(reservatio.getPassenger().getPassengerId())).withRel("Show All Reservations By Passenger");
            Link link8 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).deleteReservation(0)).withRel("Delete the Reservation");

            entityModel.add(link6);
            entityModel.add(link7);
            entityModel.add(link8);

            entityModel.add(link2);

            return entityModel;

        }
        catch (NoSuchElementException ex)
        {
            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
            return EntityModel.of(response);
        }
    }
}

