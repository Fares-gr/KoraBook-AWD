package tn.esprit.korabook.paiement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import tn.esprit.korabook.paiement.entity.MethodePaiement;

/** Corps de POST /api/paiements. */
public record PaiementRequest(
        @NotNull(message = "reservationId est obligatoire") Long reservationId,
        @NotBlank(message = "joueurId est obligatoire") String joueurId,
        @NotNull(message = "le montant est obligatoire") @Positive(message = "le montant doit être positif") BigDecimal montant,
        @NotNull(message = "la méthode de paiement est obligatoire") MethodePaiement methode) {
}
