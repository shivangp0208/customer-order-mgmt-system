package com.shivangp0208.projects.order_product_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shivangp0208.projects.order_product_manager.domain.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

}
