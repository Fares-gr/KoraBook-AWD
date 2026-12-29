package tn.esprit.korabook.reservation.config;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import tn.esprit.korabook.reservation.dto.ReservationRequest;
import tn.esprit.korabook.reservation.repository.ReservationRepository;
import tn.esprit.korabook.reservation.service.ReservationService;

/** Insère deux réservations de démonstration si la base est vide (sauf pendant les tests). */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initReservations(ReservationRepository repository, ReservationService service) {
        return args -> {
            if (repository.count() == 0) {
                LocalDate dans3Jours = LocalDate.now().plusDays(3);
                try {
                    service.create(new ReservationRequest(1L, "joueur1", dans3Jours, LocalTime.of(19, 0)));
                    service.create(new ReservationRequest(2L, "joueur2", dans3Jours, LocalTime.of(10, 0)));
                } catch (Exception e) {
                    System.out.println("Données de démonstration non créées : " + e.getMessage());
                }
            }
        };
    }
}
