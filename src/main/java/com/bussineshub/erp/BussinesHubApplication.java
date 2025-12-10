package com.bussineshub.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Clase principal de la aplicación BusinessHub ERP
 *
 * @SpringBootApplication: Combina @Configuration, @EnableAutoConfiguration y @ComponentScan
 * @EnableJpaAuditing: Habilita auditoría automática (createdAt, updatedAt)
 */
@SpringBootApplication
@EnableJpaAuditing
public class BussinesHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(BussinesHubApplication.class, args);
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   BusinessHub ERP API iniciado ✓       ║");
        System.out.println("║   Puerto: 8080                         ║");
        System.out.println("║   Swagger: /api/swagger-ui.html        ║");
        System.out.println("╚════════════════════════════════════════╝");
    }
}