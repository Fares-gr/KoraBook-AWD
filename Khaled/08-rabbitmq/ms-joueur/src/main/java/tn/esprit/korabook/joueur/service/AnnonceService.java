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
import tn.esprit.korabook.joueur.messaging.AnnonceProducer;
import tn.esprit.korabook.joueur.repository.AnnonceRepository;

@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final AnnonceProducer annonceProducer;

    public AnnonceService(AnnonceRepository annonceRepository, AnnonceProducer annonceProducer) {
        this.annonceRepository = annonceRepository;
        this.annonceProducer = annonceProducer;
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

        // Publication asynchrone dans RabbitMQ (consommée par ms-complexe)
        annonceProducer.envoyerNotification("Nouvelle annonce : il manque " + saved.getPlacesTotal() + " joueur(s) de "
                + saved.getSport() + " au " + saved.getTerrainNom() + " (" + saved.getVille() + ") le "
                + saved.getDate() + " à " + saved.getHeure());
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
