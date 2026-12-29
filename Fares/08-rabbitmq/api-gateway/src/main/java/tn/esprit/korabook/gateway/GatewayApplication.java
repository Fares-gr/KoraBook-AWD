package tn.esprit.korabook.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway : point d'entrée unique de KoraBook.
 * Les routes sont définies dans application-dynamic.properties (Eureka, lb://)
 * ou application-static.properties (adresse en dur). Voir README.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
