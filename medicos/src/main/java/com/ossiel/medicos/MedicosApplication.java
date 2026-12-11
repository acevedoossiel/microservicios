package com.ossiel.medicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.ossiel.medicos", "com.ossiel.commons"})
public class MedicosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicosApplication.class, args);
    }

}
