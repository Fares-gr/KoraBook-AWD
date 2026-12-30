package tn.esprit.korabook.complexe.dto;

import java.time.LocalTime;

public record ComplexeResponse(Long id, String nom, String adresse, String ville, String telephone,
                               String gerantId, LocalTime heureOuverture, LocalTime heureFermeture,
                               String statut, int nombreTerrains) {
}
