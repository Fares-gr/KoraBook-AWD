package tn.esprit.korabook.joueur.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import tn.esprit.korabook.joueur.document.Equipe;

public interface EquipeRepository extends MongoRepository<Equipe, String> {

    List<Equipe> findByMembresContaining(String joueurId);
}
