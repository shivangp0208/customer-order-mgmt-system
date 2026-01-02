package com.shivangp0208.projects.customer_manager.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.github.dozermapper.core.DozerBeanMapperBuilder;
import com.github.dozermapper.core.Mapper;
import com.shivangp0208.projects.customer_manager.domain.Customer;
import com.shivangp0208.projects.customer_manager.models.CustomerDTO;
import com.shivangp0208.projects.customer_manager.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class BootstrapLoader implements CommandLineRunner {

        private final CustomerRepository customerRepository;

        @Override
        public void run(String... args) throws Exception {
                if (customerRepository.count() == 0) {
                        log.debug("BootstrapLoader: Intializing Customer Repo...");
                        loadCustomers();
                } else {
                        log.debug("BootstrapLoader: Customer DB already filled");
                }
        }

        private void loadCustomers() {
                Mapper mapper = DozerBeanMapperBuilder.buildDefault();

                CustomerDTO c1 = CustomerDTO.builder()
                                .customerName("Samarth Pandhya")
                                .customerTier(1)
                                .build();
                CustomerDTO c2 = CustomerDTO.builder()
                                .customerName("Aarav Mehta")
                                .customerTier(2)
                                .build();
                CustomerDTO c3 = CustomerDTO.builder()
                                .customerName("Riya Sharma")
                                .customerTier(1)
                                .build();
                CustomerDTO c4 = CustomerDTO.builder()
                                .customerName("Kunal Verma")
                                .customerTier(3)
                                .build();
                CustomerDTO c5 = CustomerDTO.builder()
                                .customerName("Neha Patel")
                                .customerTier(2)
                                .build();

                customerRepository.save(mapper.map(c1, Customer.class));
                customerRepository.save(mapper.map(c2, Customer.class));
                customerRepository.save(mapper.map(c3, Customer.class));
                customerRepository.save(mapper.map(c4, Customer.class));
                customerRepository.save(mapper.map(c5, Customer.class));
        }

}
