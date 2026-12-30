package tn.esprit.korabook.joueur.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import tn.esprit.korabook.joueur.document.Niveau;

public record AnnonceRequest(
        @NotBlank(message = "auteurId est obligatoire") String auteurId,
        @NotNull(message = "reservationId est obligatoire") Long reservationId,
        @NotBlank(message = "le nom du terrain est obligatoire") String terrainNom,
        @NotBlank(message = "la ville est obligatoire") String ville,
        @NotBlank(message = "le sport est obligatoire") String sport,
        @NotNull @FutureOrPresent(message = "la date doit être aujourd'hui ou plus tard") LocalDate date,
        @NotNull(message = "l'heure est obligatoire") LocalTime heure,
        Niveau niveauRecherche,
        @Min(value = 1, message = "au moins 1 place") @Max(value = 10, message = "10 places maximum") int placesTotal) {
}
