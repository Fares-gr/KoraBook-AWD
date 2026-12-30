package tn.esprit.korabook.complexe.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import tn.esprit.korabook.complexe.entity.TypeJour;

public record TarifDto(
        @NotNull TypeJour typeJour,
        @NotNull LocalTime heureDebut,
        @NotNull LocalTime heureFin,
        @NotNull @Positive(message = "le prix doit être positif") BigDecimal prix) {
}
