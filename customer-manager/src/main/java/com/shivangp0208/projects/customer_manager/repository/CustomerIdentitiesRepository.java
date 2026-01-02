package com.shivangp0208.projects.customer_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shivangp0208.projects.customer_manager.domain.CustomerIdentities;

@Repository
public interface CustomerIdentitiesRepository extends JpaRepository<CustomerIdentities, Long> {
    Optional<CustomerIdentities> findByProviderSub(String providerSub);
}
