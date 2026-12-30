package tn.esprit.korabook.joueur.repository;

import java.util.List;

import tn.esprit.korabook.joueur.document.StatutAnnonce;

import org.springframework.data.mongodb.repository.MongoRepository;

import tn.esprit.korabook.joueur.document.Annonce;

public interface AnnonceRepository extends MongoRepository<Annonce, String> {

    List<Annonce> findByStatut(StatutAnnonce statut);

    long countByStatut(StatutAnnonce statut);
}
