package tn.esprit.korabook.paiement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** ms-paiement : mouvements d'argent (acomptes, remboursements). */
@SpringBootApplication
@EnableDiscoveryClient
public class PaiementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaiementApplication.class, args);
    }
}
