package tn.esprit.korabook.complexe.dto;

import java.math.BigDecimal;

/** Réponse de GET /api/terrains/{id}/tarif : contrat utilisé par ms-reservation. */
public record TarifTerrainResponse(Long terrainId, String terrainNom, Long complexeId, String complexeNom,
                                   String sport, boolean reservable, int dureeMinutes, BigDecimal prix) {
}
