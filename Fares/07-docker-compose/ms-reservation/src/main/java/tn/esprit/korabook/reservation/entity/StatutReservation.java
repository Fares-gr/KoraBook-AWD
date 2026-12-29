package tn.esprit.korabook.reservation.entity;

/**
 * EN_ATTENTE_PAIEMENT -> CONFIRMEE -> TERMINEE | NON_PRESENTEE
 * EN_ATTENTE_PAIEMENT | CONFIRMEE -> ANNULEE
 */
public enum StatutReservation {
    EN_ATTENTE_PAIEMENT, CONFIRMEE, ANNULEE, TERMINEE, NON_PRESENTEE
}
