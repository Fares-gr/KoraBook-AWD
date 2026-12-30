package tn.esprit.korabook.paiement.dto;

/** nouveau = false quand la même clé d'idempotence a déjà été traitée (aucun nouveau débit). */
public record ResultatPaiement(PaiementResponse paiement, boolean nouveau) {
}
