package com.manoj.ars.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.manoj.ars.entity.Passenger;
import com.manoj.ars.entity.Payment;
import com.manoj.ars.entity.Reservation;
import com.manoj.ars.entity.Status;
import com.manoj.ars.entity.Flight;
import com.manoj.ars.exception.InvalidRequestException;
import com.manoj.ars.repository.FlightRepository;
import com.manoj.ars.repository.PassengerRepository;
import com.manoj.ars.repository.PaymentRepository;
import com.manoj.ars.repository.ReservationRepository;
import com.manoj.ars.util.EmailUtil;
import com.manoj.ars.util.PdfGenerator;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;


@Service
public class ReservationService
{	@Autowired
ReservationRepository reservationRepository;
    @Autowired
    PaymentRepository paymentRepository;
    @Autowired
    PassengerRepository passengerRepo;

    @Autowired
    FlightRepository flightRepo;

    @Autowired
    PdfGenerator pdfGenerator;
    @Autowired
    EmailUtil emailUtil;
    public Reservation addingReservation(Payment payment,int passengerId,int flightId) throws InvalidRequestException, NoSuchElementException
    {



        Optional<Passenger> optionalPassenger = passengerRepo.findById(passengerId);
        if(!optionalPassenger.isPresent()) throw new NoSuchElementException("Passenger not exists with id="+passengerId);
        Passenger passenger = optionalPassenger.get();

        Optional<Flight> optionalFlight = flightRepo.findById(flightId);
        if(!optionalFlight.isPresent()) throw new NoSuchElementException("Flight not exists with id="+flightId);

        Flight flight = optionalFlight.get();


        if(flight.getStatus().toString().equals(Status.CANCELLED.toString()))
            throw new InvalidRequestException("Flight is Cancelled");

        payment.setPaidDate(LocalDateTime.now());

        if (payment.getAmount()!=flight.getPrice() ) {
            throw new InvalidRequestException(" paid amount is not equal to ticket price ,Invalid Payment Details  Provided for the reservation ");

        }


        if(flight.getAvailableSeat() > 0)
        {
            paymentRepository.save(payment);


            Reservation reservation =new Reservation();
            reservation.setReservationDate(LocalDateTime.now());
            reservation.setFlight(flight);
            reservation.setPassenger(passenger);
            reservation.setPayment(payment);
            reservationRepository.save(reservation);

            flight.setAvailableSeat(flight.getAvailableSeat()-1);

            flightRepo.save(flight);
            String filePath = System.getProperty("user.home")
                    + "\\Downloads\\"
                    + reservation.getReservationId()
                    + ".pdf";

            String nameGenrator = reservation.getReservationId()
                    + "_ticket_"
                    + reservation.getReservationId()
                    + ".pdf";

            pdfGenerator.generatePdf(reservation,filePath);
            emailUtil.sendEmail(nameGenrator,reservation.getPassenger().getEmail(), filePath,reservation);

            return reservation;

        }
        else {
            throw new InvalidRequestException("flight already full with flightid: "+flightId);

        }
    }


}






