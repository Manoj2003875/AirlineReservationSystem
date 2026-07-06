package com.manoj.ars.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manoj.ars.entity.Reservation;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    List<Reservation> findByPassengerPassengerId(Integer passengerId);

    List<Reservation> findByFlightFlightId(Integer flightId);

}
