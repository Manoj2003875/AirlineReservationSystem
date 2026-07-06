package com.manoj.ars.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manoj.ars.entity.Passenger;

@Repository
public interface PassengerRepository extends JpaRepository<Passenger, Integer>
{
    Object findPassengerByEmail(String email);

    Passenger findPassengerByPassportNumber(String pn);



}
