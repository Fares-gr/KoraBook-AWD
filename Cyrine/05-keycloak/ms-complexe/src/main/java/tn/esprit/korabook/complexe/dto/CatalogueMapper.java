package tn.esprit.korabook.complexe.dto;

import tn.esprit.korabook.complexe.entity.Complexe;
import tn.esprit.korabook.complexe.entity.Terrain;

public final class CatalogueMapper {

    private CatalogueMapper() {
    }

    public static ComplexeResponse toResponse(Complexe c) {
        return new ComplexeResponse(c.getId(), c.getNom(), c.getAdresse(), c.getVille(), c.getTelephone(),
                c.getGerantId(), c.getHeureOuverture(), c.getHeureFermeture(), c.getStatut().name(),
                c.getTerrains().size());
    }

    public static TerrainResponse toResponse(Terrain t) {
        return new TerrainResponse(t.getId(), t.getNom(), t.getSport().name(), t.isCouvert(), t.isEclaire(),
                t.getCapaciteJoueurs(), t.getDureeCreneauMinutes(), t.getStatut().name(),
                t.getComplexe().getId(), t.getComplexe().getNom(),
                t.getTarifs().stream()
                        .map(x -> new TarifDto(x.getTypeJour(), x.getHeureDebut(), x.getHeureFin(), x.getPrix()))
                        .toList());
    }
}
