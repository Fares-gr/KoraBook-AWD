package tn.esprit.korabook.joueur.dto;

import jakarta.validation.constraints.NotBlank;

public record EquipeRequest(
        @NotBlank(message = "le nom est obligatoire") String nom,
        @NotBlank(message = "le sport est obligatoire") String sport,
        @NotBlank(message = "capitaineId est obligatoire") String capitaineId) {
}
