package com.manoj.ars.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manoj.ars.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {


}

