package tn.esprit.korabook.joueur.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import tn.esprit.korabook.joueur.document.Joueur;

public interface JoueurRepository extends MongoRepository<Joueur, String> {

    Optional<Joueur> findByKeycloakId(String keycloakId);

    boolean existsByKeycloakId(String keycloakId);

    List<Joueur> findByVilleIgnoreCase(String ville);
}
