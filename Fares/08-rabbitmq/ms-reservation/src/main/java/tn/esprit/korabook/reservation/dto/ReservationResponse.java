package tn.esprit.korabook.reservation.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        String reference,
        Long terrainId,
        String terrainNom,
        String joueurId,
        LocalDate date,
        LocalTime heureDebut,
        LocalTime heureFin,
        BigDecimal montantTotal,
        BigDecimal montantAcompte,
        String statut,
        LocalDateTime dateCreation,
        String motifAnnulation) {
}
