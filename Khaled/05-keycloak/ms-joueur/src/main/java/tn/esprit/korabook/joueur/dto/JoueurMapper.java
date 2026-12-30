package tn.esprit.korabook.joueur.dto;

import tn.esprit.korabook.joueur.document.Annonce;
import tn.esprit.korabook.joueur.document.Equipe;
import tn.esprit.korabook.joueur.document.Joueur;

public final class JoueurMapper {

    private JoueurMapper() {
    }

    public static JoueurResponse toResponse(Joueur j) {
        return new JoueurResponse(j.getId(), j.getKeycloakId(), j.getNom(), j.getPrenom(), j.getEmail(),
                j.getTelephone(), j.getVille(), j.getSportsPreferes(),
                j.getNiveau() == null ? null : j.getNiveau().name(), j.getPostePrefere(),
                j.getFiabilite().getReservationsHonorees(), j.getFiabilite().getAbsences(),
                j.getFiabilite().getScore(), j.getDateInscription());
    }

    public static EquipeResponse toResponse(Equipe e) {
        return new EquipeResponse(e.getId(), e.getNom(), e.getSport(), e.getCapitaineId(), e.getMembres());
    }

    public static AnnonceResponse toResponse(Annonce a) {
        return new AnnonceResponse(a.getId(), a.getAuteurId(), a.getReservationId(), a.getTerrainNom(),
                a.getVille(), a.getSport(), a.getDate(), a.getHeure(),
                a.getNiveauRecherche() == null ? null : a.getNiveauRecherche().name(), a.getPlacesTotal(),
                a.getPlacesRestantes(), a.getParticipants(), a.getStatut().name(), a.getDateCreation());
    }
}
