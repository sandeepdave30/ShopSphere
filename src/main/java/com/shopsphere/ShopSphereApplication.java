package com.shopsphere;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * ShopSphere E-commerce Backend Application
 * 
 * A comprehensive microservices-based e-commerce platform featuring:
 * - JWT Authentication & Authorization
 * - Redis Caching for Performance
 * - RESTful APIs with OpenAPI Documentation
 * - Role-based Access Control
 * - Comprehensive Testing Suite
 * 
 * @author Sandeep Dave
 * @version 1.0.0
 * @since November 2024
 */
@SpringBootApplication
@EnableCaching
@EnableTransactionManagement
public class ShopSphereApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopSphereApplication.class, args);
        System.out.println("ShopSphere Backend Application Started Successfully!");
        System.out.println("Access API Documentation at: http://localhost:8080/swagger-ui.html");
        System.out.println("Access Actuator Health Check at: http://localhost:8080/actuator/health");
    }
}
