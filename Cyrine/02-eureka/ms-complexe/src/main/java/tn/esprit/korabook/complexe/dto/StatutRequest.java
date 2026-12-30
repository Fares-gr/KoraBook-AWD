package tn.esprit.korabook.complexe.dto;

import jakarta.validation.constraints.NotBlank;

public record StatutRequest(@NotBlank(message = "le statut est obligatoire") String statut) {
}
