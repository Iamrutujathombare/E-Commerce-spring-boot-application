package com.example.ecommerce;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;

@SpringBootApplication
public class EcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.save(new Product(null, "Basic T-Shirt", "Comfort cotton t-shirt", 299.0, 100));
                productRepository.save(new Product(null, "Running Shoes", "Lightweight running shoes", 2499.0, 50));
                productRepository.save(new Product(null, "Water Bottle", "1L stainless steel", 499.0, 150));
            }
        };
    }
}
