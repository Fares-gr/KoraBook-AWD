package tn.esprit.korabook.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** ms-reservation : cœur du domaine KoraBook (créneaux et réservations). */
@SpringBootApplication
@EnableDiscoveryClient
public class ReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationApplication.class, args);
    }
}
