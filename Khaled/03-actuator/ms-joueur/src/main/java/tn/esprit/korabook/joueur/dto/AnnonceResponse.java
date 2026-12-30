package tn.esprit.korabook.joueur.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AnnonceResponse(String id, String auteurId, Long reservationId, String terrainNom, String ville,
                              String sport, LocalDate date, LocalTime heure, String niveauRecherche,
                              int placesTotal, int placesRestantes, List<String> participants, String statut,
                              Instant dateCreation) {
}
