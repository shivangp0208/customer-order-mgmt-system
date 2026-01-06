package com.shivangp0208.projects.order_product_manager.service;

import com.shivangp0208.projects.order_product_manager.config.FeignClientConfiguration;
import com.shivangp0208.projects.order_product_manager.models.CustomerDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "customer-service", url = "http://localhost:8081", path = "/api/v1/customers", configuration = FeignClientConfiguration.class)
public interface FeignClientService {

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> getOneCustomer(@PathVariable Long customerId);

    @PatchMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> updateCustomerTier(@PathVariable Long customerId,
            @RequestBody CustomerDTO customerDTO);
}
