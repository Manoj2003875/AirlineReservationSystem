package com.manoj.ars.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manoj.ars.entity.Flight;
import com.manoj.ars.entity.Status;

import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Integer>
{


    List<Flight> findByStatus(Status status);

    List<Flight> findBySourceAndDestinationAndStatus(String source, String destination, Status status);

}
