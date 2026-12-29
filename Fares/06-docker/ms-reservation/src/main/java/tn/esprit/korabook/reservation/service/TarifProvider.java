package tn.esprit.korabook.reservation.service;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * D'où vient le prix d'un créneau ? Interface pour pouvoir changer la source :
 * - ateliers : TarifParDefaut (grille fixe, ms-reservation fonctionne seul)
 * - projet final : appel OpenFeign à ms-complexe (GET /api/terrains/{id}/tarif)
 */
public interface TarifProvider {

    TarifInfo getTarif(Long terrainId, LocalDate date, LocalTime heure);
}
