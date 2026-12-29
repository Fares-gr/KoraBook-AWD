package tn.esprit.korabook.reservation.service;

import java.math.BigDecimal;

/** Prix et informations d'un terrain pour un créneau donné. */
public record TarifInfo(String terrainNom, BigDecimal prix, int dureeMinutes, boolean reservable) {
}
