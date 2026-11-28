package com.packwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point d'entrée de l'API PackWise. */
@SpringBootApplication
public class PackWiseApplication {
    public static void main(String[] args) {
        SpringApplication.run(PackWiseApplication.class, args);
    }
}
