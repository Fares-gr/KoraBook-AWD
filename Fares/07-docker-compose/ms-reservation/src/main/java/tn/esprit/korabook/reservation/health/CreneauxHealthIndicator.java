package tn.esprit.korabook.reservation.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import tn.esprit.korabook.reservation.entity.StatutReservation;
import tn.esprit.korabook.reservation.repository.ReservationRepository;

/**
 * HealthIndicator personnalisé (composant "creneaux" de /actuator/health) :
 * vérifie que la table des réservations répond et publie quelques chiffres utiles.
 */
@Component("creneaux")
public class CreneauxHealthIndicator implements HealthIndicator {

    private final ReservationRepository reservationRepository;

    public CreneauxHealthIndicator(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Health health() {
        try {
            long total = reservationRepository.count();
            long enAttente = reservationRepository.findByStatut(StatutReservation.EN_ATTENTE_PAIEMENT).size();
            return Health.up()
                    .withDetail("reservations", total)
                    .withDetail("enAttentePaiement", enAttente)
                    .build();
        } catch (Exception e) {
            return Health.down(e).withDetail("raison", "table des réservations inaccessible").build();
        }
    }
}
