package com.shopsphere.product.config;

import com.shopsphere.product.entity.Product;
import com.shopsphere.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedProducts(ProductRepository products) {
        return args -> {
            if (products.count() == 0) {
                products.saveAll(List.of(
                        new Product("Mechanical Keyboard", "Hot-swappable 75% keyboard", new BigDecimal("89.99"), 25),
                        new Product("Wireless Mouse", "Ergonomic, 2.4GHz", new BigDecimal("24.50"), 50),
                        new Product("USB-C Hub", "7-in-1 hub with HDMI", new BigDecimal("39.00"), 10),
                        new Product("27in Monitor", "QHD IPS display", new BigDecimal("279.00"), 5)));
            }
        };
    }
}
