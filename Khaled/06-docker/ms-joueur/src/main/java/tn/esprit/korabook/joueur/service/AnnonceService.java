package tn.esprit.korabook.joueur.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.korabook.joueur.document.Annonce;
import tn.esprit.korabook.joueur.document.StatutAnnonce;
import tn.esprit.korabook.joueur.dto.AnnonceRequest;
import tn.esprit.korabook.joueur.dto.AnnonceResponse;
import tn.esprit.korabook.joueur.dto.JoueurMapper;
import tn.esprit.korabook.joueur.exception.ConflictException;
import tn.esprit.korabook.joueur.exception.ResourceNotFoundException;
import tn.esprit.korabook.joueur.repository.AnnonceRepository;

@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;

    public AnnonceService(AnnonceRepository annonceRepository) {
        this.annonceRepository = annonceRepository;
    }

    /** Annonces ouvertes, filtrées par ville et/ou sport. */
    public List<AnnonceResponse> list(String ville, String sport) {
        return annonceRepository.findByStatut(StatutAnnonce.OUVERTE).stream()
                .filter(a -> ville == null || a.getVille().equalsIgnoreCase(ville))
                .filter(a -> sport == null || a.getSport().equalsIgnoreCase(sport))
                .map(JoueurMapper::toResponse)
                .toList();
    }

    public AnnonceResponse getById(String id) {
        return JoueurMapper.toResponse(find(id));
    }

    public AnnonceResponse create(AnnonceRequest r) {
        Annonce a = Annonce.builder()
                .auteurId(r.auteurId()).reservationId(r.reservationId()).terrainNom(r.terrainNom())
                .ville(r.ville()).sport(r.sport()).date(r.date()).heure(r.heure())
                .niveauRecherche(r.niveauRecherche()).placesTotal(r.placesTotal()).placesRestantes(r.placesTotal())
                .participants(new ArrayList<>()).statut(StatutAnnonce.OUVERTE).dateCreation(Instant.now())
                .build();
        Annonce saved = annonceRepository.save(a);
        return JoueurMapper.toResponse(saved);
    }

    /** Rejoindre un match : 409 si complet, si déjà inscrit ou si on est l'auteur. */
    public AnnonceResponse rejoindre(String id, String joueurId) {
        Annonce a = find(id);
        if (a.getStatut() != StatutAnnonce.OUVERTE || a.getPlacesRestantes() == 0) {
            throw new ConflictException("Ce match est complet ou n'est plus ouvert");
        }
        if (a.getAuteurId().equals(joueurId) || a.getParticipants().contains(joueurId)) {
            throw new ConflictException("Le joueur " + joueurId + " participe déjà à ce match");
        }
        a.getParticipants().add(joueurId);
        a.setPlacesRestantes(a.getPlacesRestantes() - 1);
        if (a.getPlacesRestantes() == 0) {
            a.setStatut(StatutAnnonce.COMPLETE);
        }
        return JoueurMapper.toResponse(annonceRepository.save(a));
    }

    public void quitter(String id, String joueurId) {
        Annonce a = find(id);
        if (!a.getParticipants().remove(joueurId)) {
            throw new ResourceNotFoundException("Le joueur " + joueurId + " ne participe pas à ce match");
        }
        a.setPlacesRestantes(a.getPlacesRestantes() + 1);
        if (a.getStatut() == StatutAnnonce.COMPLETE) {
            a.setStatut(StatutAnnonce.OUVERTE);
        }
        annonceRepository.save(a);
    }

    private Annonce find(String id) {
        return annonceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Annonce " + id + " introuvable"));
    }
}
