package com.quickserve;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class QuickServeApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuickServeApplication.class, args);
    }

    @Bean
    public CommandLineRunner databaseSchemaFix(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                // Drop the NOT NULL constraint on service_id as Hibernate 'update' doesn't do it automatically
                jdbcTemplate.execute("ALTER TABLE bookings MODIFY COLUMN service_id BIGINT NULL;");
                System.out.println("==========================================================");
                System.out.println("SUCCESS: Database schema fixed (service_id is now nullable)");
                System.out.println("==========================================================");
            } catch (Exception e) {
                System.out.println("Notice: Could not modify bookings table (it might already be fixed or doesn't exist yet).");
            }
        };
    }
}
