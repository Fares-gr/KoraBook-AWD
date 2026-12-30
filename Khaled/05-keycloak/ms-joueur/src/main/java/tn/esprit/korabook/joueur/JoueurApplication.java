package tn.esprit.korabook.joueur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** ms-joueur : communauté des joueurs (profils, équipes, annonces de matchs). */
@SpringBootApplication
@EnableDiscoveryClient
public class JoueurApplication {

    public static void main(String[] args) {
        SpringApplication.run(JoueurApplication.class, args);
    }
}
