package tn.esprit.korabook.joueur.document;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** « Il nous manque N joueurs » : annonce liée à une réservation de ms-reservation. */
@Document(collection = "annonces")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Annonce {

    @Id
    private String id;

    private String auteurId;
    private Long reservationId;

    private String terrainNom;
    private String ville;
    private String sport;
    private LocalDate date;
    private LocalTime heure;

    private Niveau niveauRecherche;
    private int placesTotal;
    private int placesRestantes;

    @Builder.Default
    private List<String> participants = new ArrayList<>();

    private StatutAnnonce statut;
    private Instant dateCreation;
}
