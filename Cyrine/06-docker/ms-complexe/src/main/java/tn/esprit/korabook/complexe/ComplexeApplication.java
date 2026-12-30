package tn.esprit.korabook.complexe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** ms-complexe : catalogue de l'offre sportive (complexes, terrains, tarifs). */
@SpringBootApplication
@EnableDiscoveryClient
public class ComplexeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComplexeApplication.class, args);
    }
}
