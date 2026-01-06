package com.shivangp0208.projects.customer_manager.web.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.shivangp0208.projects.customer_manager.config.PaginationProperties;
import com.shivangp0208.projects.customer_manager.models.CustomerDTO;
import com.shivangp0208.projects.customer_manager.service.CustomerService;

import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;

@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final PaginationProperties paginationProperties;

    @GetMapping
    public ResponseEntity<Page<CustomerDTO>> getAllCustomer(
            @RequestParam(value = "pageNumber", required = false) @Min(value = 0, message = "page number cannot be less than 0") Integer pageNumber,
            @RequestParam(value = "pageSize", required = false) @Min(value = 1, message = "page size cannot be less than 1") Integer pageSize,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "isAscending", required = false) Boolean isAscending) {

        log.info("getAllCustomer: validating pagination properties");

        pageNumber = pageNumber == null ? paginationProperties.getDEFAULT_PAGE_NUMBER() : pageNumber;
        pageSize = pageSize == null ? paginationProperties.getDEFAULT_PAGE_SIZE() : pageSize;
        isAscending = isAscending == null ? paginationProperties.getDEFAULT_IS_ASCENDING() : isAscending;
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = paginationProperties.getDEFAULT_SORT_BY();
        }

        Sort sorting = isAscending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sorting);

        return new ResponseEntity<>(customerService.getAllCustomer(pageable), HttpStatus.OK);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> getOneCustomer(@PathVariable Long customerId) {
        return new ResponseEntity<>(customerService.getOneCustomer(customerId), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<CustomerDTO> createNewCustomer(@RequestBody CustomerDTO customerDTO) {
        return new ResponseEntity<>(customerService.addNewCustomer(customerDTO), HttpStatus.CREATED);
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable Long customerId) {
        customerService.deleteCustomer(customerId);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long customerId,
            @RequestBody CustomerDTO customerDTO) {
        return new ResponseEntity<>(customerService.updateCustomer(customerId, customerDTO), HttpStatus.CREATED);
    }

    @PatchMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> updateCustomerDetail(@PathVariable Long customerId,
            @RequestBody CustomerDTO customerDTO) {
        return new ResponseEntity<>(customerService.updateCustomerTier(customerId, customerDTO), HttpStatus.OK);
    }
}
