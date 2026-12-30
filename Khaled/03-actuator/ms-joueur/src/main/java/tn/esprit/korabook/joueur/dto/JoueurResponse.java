package tn.esprit.korabook.joueur.dto;

import java.time.Instant;
import java.util.List;

public record JoueurResponse(String id, String keycloakId, String nom, String prenom, String email,
                             String telephone, String ville, List<String> sportsPreferes, String niveau,
                             String postePrefere, int reservationsHonorees, int absences, int scoreFiabilite,
                             Instant dateInscription) {
}
