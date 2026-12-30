package tn.esprit.korabook.complexe.dto;

import java.util.List;

public record TerrainResponse(Long id, String nom, String sport, boolean couvert, boolean eclaire,
                              Integer capaciteJoueurs, Integer dureeCreneauMinutes, String statut,
                              Long complexeId, String complexeNom, List<TarifDto> tarifs) {
}
