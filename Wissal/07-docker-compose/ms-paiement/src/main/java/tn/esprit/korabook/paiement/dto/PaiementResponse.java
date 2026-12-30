package tn.esprit.korabook.paiement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementResponse(Long id, Long reservationId, String joueurId, BigDecimal montant, String devise,
                               String methode, String statut, String referenceTransaction,
                               LocalDateTime dateCreation, BigDecimal montantRembourse) {
}
