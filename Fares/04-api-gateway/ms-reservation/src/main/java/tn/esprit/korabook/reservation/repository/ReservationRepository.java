package tn.esprit.korabook.reservation.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.korabook.reservation.entity.Reservation;
import tn.esprit.korabook.reservation.entity.StatutReservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTerrainIdAndDateReservationAndHeureDebutAndStatutIn(
            Long terrainId, LocalDate date, LocalTime heureDebut, Collection<StatutReservation> statuts);

    List<Reservation> findByTerrainIdAndDateReservationAndStatutIn(
            Long terrainId, LocalDate date, Collection<StatutReservation> statuts);

    List<Reservation> findByJoueurId(String joueurId);

    List<Reservation> findByStatut(StatutReservation statut);
}
