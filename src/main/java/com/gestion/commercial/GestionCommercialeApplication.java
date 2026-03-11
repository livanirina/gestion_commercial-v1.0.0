package com.gestion.commercial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class GestionCommercialeApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionCommercialeApplication.class, args);
    }
}
