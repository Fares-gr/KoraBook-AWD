package tn.esprit.korabook.paiement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RemboursementRequest(
        @NotNull @Positive(message = "le montant doit être positif") BigDecimal montant,
        @NotBlank(message = "le motif est obligatoire") String motif) {
}
