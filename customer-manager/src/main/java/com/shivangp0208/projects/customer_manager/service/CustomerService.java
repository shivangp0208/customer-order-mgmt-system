package com.shivangp0208.projects.customer_manager.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.shivangp0208.projects.customer_manager.models.CustomerDTO;

public interface CustomerService {
    public CustomerDTO addNewCustomer(CustomerDTO customerDTO);

    public Page<CustomerDTO> getAllCustomer(Pageable pageReq);

    public CustomerDTO getOneCustomer(Long customerId);

    public void deleteCustomer(Long customerId);

    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO);

    public CustomerDTO updateCustomerTier(Long customerId, CustomerDTO customerDTO);
}
