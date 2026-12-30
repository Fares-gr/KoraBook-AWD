package tn.esprit.korabook.paiement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RemboursementResponse(Long id, Long paiementId, BigDecimal montant, String motif,
                                    LocalDateTime date) {
}
