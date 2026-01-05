package com.shivangp0208.projects.customer_manager.service;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.dozermapper.core.Mapper;
import com.shivangp0208.projects.customer_manager.domain.Customer;
import com.shivangp0208.projects.customer_manager.domain.CustomerIdentities;
import com.shivangp0208.projects.customer_manager.models.CustomerDTO;
import com.shivangp0208.projects.customer_manager.repository.CustomerIdentitiesRepository;
import com.shivangp0208.projects.customer_manager.repository.CustomerRepository;
import com.shivangp0208.projects.customer_manager.web.exceptions.CustomerNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerIdentitiesRepository customerIdentitiesRepository;
    private final Mapper mapper;

    @Override
    public CustomerDTO getOneCustomer(Long customerId) {
        log.info("getOneCustomer: fetching one customers from repo base on id");

        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);

        optionalCustomer.orElseThrow(() -> {
            log.error("getOneCustomer: invalid customer id, unable to find customer with given id");
            return new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerId);
        });

        log.debug("getOneCustomer: customer found successfully");
        return mapper.map(optionalCustomer.get(), CustomerDTO.class);

    }

    @Override
    public Page<CustomerDTO> getAllCustomer(Pageable pageReq) {
        log.debug("getAllCustomer: fetching all customers from repo");

        return customerRepository
                .findAll(pageReq)
                .map(cusomer -> mapper.map(cusomer, CustomerDTO.class));
    }

    @Override
    @Transactional
    public CustomerDTO addNewCustomer(CustomerDTO customerDTO) {
        log.debug("addNewCustomer: adding new customer in repo");

        log.debug("addNewCustomer: creating new customer object");
        CustomerDTO newCustomer = CustomerDTO.builder()
                .customerName(customerDTO.getCustomerName())
                .customerTier(customerDTO.getCustomerTier())
                .build();

        log.debug("addNewCustomer: saving new customer in repo");
        Customer savedCustomer = customerRepository.save(mapper.map(newCustomer, Customer.class));

        log.info("addNewCustomer: checking for customer authorization by getting security context holder obj");
        @Nullable
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken token) {
            log.debug("addNewCustomer: valid jwt token found = " + token);

            CustomerIdentities identities = new CustomerIdentities();
            identities.setCustomerId(savedCustomer.getCustomerId());
            log.debug("addNewCustomer: setting customer id to customer identity = " + savedCustomer.getCustomerId());

            String subject = token.getToken().getSubject();
            String[] splittedSubject = subject.split("\\|");

            identities.setProvider(splittedSubject[0]);
            log.debug("addNewCustomer: splitted subject's provider = " + splittedSubject[0]);

            identities.setProviderUserId(splittedSubject[1]);
            log.debug("addNewCustomer: splitted subject's provider sub claim = " + splittedSubject[1]);

            identities.setProviderSub(subject);
            log.debug("addNewCustomer: setting up sub claim from token = " + subject);

            log.debug("addNewCustomer: saving new customer identity to db");
            customerIdentitiesRepository.save(identities);
        }

        return mapper.map(savedCustomer, CustomerDTO.class);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        log.debug("deleteCustomer: deleting customer by given id");

        log.debug("deleteCustomer: fetching customer to be deleted with given id");
        customerRepository.findById(customerId).ifPresentOrElse(customer -> {

            log.debug("deleteCustomer: deleting customer fecthed with given id");
            customerRepository.delete(customer);

        }, () -> {
            log.error("deleteCustomer: invalid customer id, unable to find customer with given id");
            throw new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerId);
        });
    }

    @Override
    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {
        log.info("updateCustomer: updating customer by given id");

        log.debug("updateCustomer: fetching customer by given customer obj's id");
        Optional<Customer> customerOptional = customerRepository.findById(customerId);

        customerOptional.ifPresentOrElse(customer -> {
            customer.setCustomerName(customerDTO.getCustomerName());
            customer.setCustomerTier(customerDTO.getCustomerTier());
        }, () -> {
            log.error("updateCustomer: invalid customer id, unable to find customer with given id");
            throw new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerDTO.getCustomerId());
        });

        log.debug("updateCustomer: success updating the customer detail");
        return mapper.map(customerOptional.get(), CustomerDTO.class);
    }

    @Override
    public CustomerDTO updateCustomerTier(Long customerId, CustomerDTO customerDTO) {
        log.info("updateCustomerTier: updating customer tier by given id");

        log.debug("updateCustomerTier: fetching customer by customer id");
        Optional<Customer> customerOptional = customerRepository.findById(customerId);

        customerOptional.ifPresentOrElse(customer -> {
            customer.setCustomerName(customerDTO.getCustomerName() != null
                    ? customerDTO.getCustomerName()
                    : customer.getCustomerName());

            customer.setCustomerTier(customerDTO.getCustomerTier() != null
                    ? customerDTO.getCustomerTier()
                    : customer.getCustomerTier());
        }, () -> {
            log.error("updateCustomerTier: invalid customer id, unable to find customer with given id");
            throw new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerId);
        });

        log.debug("updateCustomerTier: success updating the customer tier");
        return mapper.map(customerOptional.get(), CustomerDTO.class);
    }

}
