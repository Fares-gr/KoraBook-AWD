package tn.esprit.korabook.joueur.config;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import tn.esprit.korabook.joueur.document.Annonce;
import tn.esprit.korabook.joueur.document.Niveau;
import tn.esprit.korabook.joueur.document.StatutAnnonce;
import tn.esprit.korabook.joueur.dto.JoueurRequest;
import tn.esprit.korabook.joueur.repository.AnnonceRepository;
import tn.esprit.korabook.joueur.repository.JoueurRepository;
import tn.esprit.korabook.joueur.service.JoueurService;

/** Données de démonstration (sauf pendant les tests). */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initJoueurs(JoueurRepository joueurs, AnnonceRepository annonces, JoueurService service) {
        return args -> {
            if (joueurs.count() == 0) {
                service.create(new JoueurRequest("joueur1", "Ben Salah", "Amine", "amine@korabook.tn", "22000000",
                        "Ariana", List.of("FOOT5", "PADEL"), Niveau.INTERMEDIAIRE, "Milieu"));
                service.create(new JoueurRequest("joueur2", "Trabelsi", "Sami", "sami@korabook.tn", "22000001",
                        "Tunis", List.of("FOOT5"), Niveau.CONFIRME, "Gardien"));
            }
            if (annonces.count() == 0) {
                annonces.save(Annonce.builder().auteurId("joueur1").reservationId(1L).terrainNom("Foot 5 - A")
                        .ville("Ariana").sport("FOOT5").date(LocalDate.now().plusDays(3)).heure(LocalTime.of(19, 0))
                        .niveauRecherche(Niveau.INTERMEDIAIRE).placesTotal(2).placesRestantes(2)
                        .statut(StatutAnnonce.OUVERTE).dateCreation(java.time.Instant.now()).build());
            }
        };
    }
}
