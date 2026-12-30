package tn.esprit.korabook.complexe.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComplexeRequest(
        @NotBlank(message = "le nom est obligatoire") String nom,
        String adresse,
        @NotBlank(message = "la ville est obligatoire") String ville,
        String telephone,
        @NotBlank(message = "gerantId est obligatoire") String gerantId,
        @NotNull(message = "l'heure d'ouverture est obligatoire") LocalTime heureOuverture,
        @NotNull(message = "l'heure de fermeture est obligatoire") LocalTime heureFermeture) {
}
