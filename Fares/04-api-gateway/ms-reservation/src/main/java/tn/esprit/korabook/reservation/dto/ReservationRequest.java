package tn.esprit.korabook.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Corps de POST /api/reservations. Le prix n'est jamais envoyé par le client. */
public record ReservationRequest(
        @NotNull(message = "terrainId est obligatoire") Long terrainId,
        @NotBlank(message = "joueurId est obligatoire") String joueurId,
        @NotNull(message = "la date est obligatoire")
        @FutureOrPresent(message = "la date doit être aujourd'hui ou plus tard") LocalDate date,
        @NotNull(message = "l'heure de début est obligatoire") LocalTime heureDebut) {
}
