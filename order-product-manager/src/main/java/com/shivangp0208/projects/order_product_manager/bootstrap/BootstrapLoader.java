package com.shivangp0208.projects.order_product_manager.bootstrap;

import java.time.LocalDate;
import java.util.Random;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.shivangp0208.projects.order_product_manager.domain.Order;
import com.shivangp0208.projects.order_product_manager.domain.OrderLine;
import com.shivangp0208.projects.order_product_manager.domain.Product;
import com.shivangp0208.projects.order_product_manager.repository.OrderLineRepository;
import com.shivangp0208.projects.order_product_manager.repository.OrderRepository;
import com.shivangp0208.projects.order_product_manager.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class BootstrapLoader implements CommandLineRunner {

        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;
        private final OrderLineRepository orderLineRepository;

        @Override
        public void run(String... args) throws Exception {
                if (orderRepository.count() < 2) {
                        loadProductDetail();
                }
        }

        private void loadProductDetail() {

                Product p1 = new Product();
                p1.setProductName("Wireless Mouse");
                p1.setProductCategory("Electronics");
                p1.setProductPrice(799.99);

                Product p2 = new Product();
                p2.setProductName("Mechanical Keyboard");
                p2.setProductCategory("Electronics");
                p2.setProductPrice(2499.00);

                Product p3 = new Product();
                p3.setProductName("Ceramic Coffee Mug");
                p3.setProductCategory("Kitchen");
                p3.setProductPrice(299.50);

                productRepository.save(p1);
                productRepository.save(p2);
                productRepository.save(p3);

                Order o1 = new Order();
                o1.setCustomerId(1L);
                o1.setOrderDate(LocalDate.now());
                o1.setDeliveryDate(LocalDate.now().plusDays(7));
                o1.setOrderStatus("PLACED");

                OrderLine ol1 = new OrderLine();
                ol1.setQuantity(new Random().nextInt(9) + 1);
                ol1.setProduct(p1);
                o1.addOrderLine(ol1);
                OrderLine ol2 = new OrderLine();
                ol2.setQuantity(new Random().nextInt(9) + 1);
                ol2.setProduct(p2);
                o1.addOrderLine(ol2);
                OrderLine ol3 = new OrderLine();
                ol3.setQuantity(new Random().nextInt(9) + 1);
                ol3.setProduct(p3);
                o1.addOrderLine(ol3);

                Order o2 = new Order();
                o2.setCustomerId(2L);
                o2.setOrderDate(LocalDate.now());
                o2.setDeliveryDate(LocalDate.now().plusDays(5));
                o2.setOrderStatus("PLACED");

                OrderLine ol4 = new OrderLine();
                ol4.setQuantity(new Random().nextInt(9) + 1);
                ol4.setProduct(p1);
                o2.addOrderLine(ol4);
                OrderLine ol5 = new OrderLine();
                ol5.setQuantity(new Random().nextInt(9) + 1);
                ol5.setProduct(p2);
                o2.addOrderLine(ol5);
                OrderLine ol6 = new OrderLine();
                ol6.setQuantity(new Random().nextInt(9) + 1);
                ol6.setProduct(p3);
                o2.addOrderLine(ol6);

                orderRepository.save(o1);
                orderRepository.save(o2);

                log.info("Bootstrap Data Loaded. Products created: " + productRepository.count());
                log.info("Bootstrap Data Loaded. Orders created: " + orderRepository.count());
                log.info("Bootstrap Data Loaded. Order Lines created: " + orderLineRepository.count());
        }
}