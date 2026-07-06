package com.manoj.ars.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manoj.ars.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Integer> {

}

