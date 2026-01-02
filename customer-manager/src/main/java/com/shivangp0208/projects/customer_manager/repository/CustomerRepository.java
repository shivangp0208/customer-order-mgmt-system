package com.shivangp0208.projects.customer_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shivangp0208.projects.customer_manager.domain.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
