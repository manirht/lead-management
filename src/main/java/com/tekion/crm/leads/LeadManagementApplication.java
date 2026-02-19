package com.tekion.crm.leads;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for Lead Management System.
 * 
 * Multi-Tenant Lead Management System using:
 * - Hexagonal Architecture (Ports & Adapters)
 * - Domain-Driven Design
 * - Tekion Java Standards
 */
@SpringBootApplication
public class LeadManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeadManagementApplication.class, args);
    }
}

