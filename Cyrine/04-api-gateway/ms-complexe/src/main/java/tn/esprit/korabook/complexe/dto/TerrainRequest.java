package tn.esprit.korabook.complexe.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import tn.esprit.korabook.complexe.entity.Sport;

public record TerrainRequest(
        @NotBlank(message = "le nom est obligatoire") String nom,
        @NotNull(message = "le sport est obligatoire") Sport sport,
        boolean couvert,
        boolean eclaire,
        @Positive Integer capaciteJoueurs,
        @NotNull @Min(value = 30, message = "un créneau dure au moins 30 minutes") Integer dureeCreneauMinutes) {
}
