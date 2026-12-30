package tn.esprit.korabook.paiement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.korabook.paiement.entity.Paiement;
import tn.esprit.korabook.paiement.entity.StatutPaiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    Optional<Paiement> findByCleIdempotence(String cleIdempotence);

    boolean existsByReservationIdAndStatut(Long reservationId, StatutPaiement statut);

    List<Paiement> findByReservationId(Long reservationId);

    List<Paiement> findByJoueurId(String joueurId);

    List<Paiement> findByStatut(StatutPaiement statut);
}
