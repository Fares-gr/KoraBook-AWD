package tn.esprit.korabook.reservation.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

/** Un créneau d'une heure d'un terrain, libre ou déjà réservé. */
public record CreneauResponse(LocalTime heureDebut, LocalTime heureFin, boolean libre, BigDecimal prix) {
}
