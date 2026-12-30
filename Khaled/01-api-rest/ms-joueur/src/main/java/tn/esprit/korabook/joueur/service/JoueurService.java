package tn.esprit.korabook.joueur.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.korabook.joueur.document.Joueur;
import tn.esprit.korabook.joueur.dto.JoueurMapper;
import tn.esprit.korabook.joueur.dto.JoueurRequest;
import tn.esprit.korabook.joueur.dto.JoueurResponse;
import tn.esprit.korabook.joueur.exception.ConflictException;
import tn.esprit.korabook.joueur.exception.ResourceNotFoundException;
import tn.esprit.korabook.joueur.repository.JoueurRepository;

@Service
public class JoueurService {

    private final JoueurRepository joueurRepository;

    public JoueurService(JoueurRepository joueurRepository) {
        this.joueurRepository = joueurRepository;
    }

    public JoueurResponse create(JoueurRequest r) {
        if (joueurRepository.existsByKeycloakId(r.keycloakId())) {
            throw new ConflictException("Un profil existe déjà pour l'utilisateur " + r.keycloakId());
        }
        Joueur j = Joueur.builder().keycloakId(r.keycloakId()).dateInscription(Instant.now()).build();
        appliquer(j, r);
        return JoueurMapper.toResponse(joueurRepository.save(j));
    }

    public List<JoueurResponse> list(String ville) {
        List<Joueur> liste = ville == null ? joueurRepository.findAll() : joueurRepository.findByVilleIgnoreCase(ville);
        return liste.stream().map(JoueurMapper::toResponse).toList();
    }

    public JoueurResponse getById(String id) {
        return JoueurMapper.toResponse(find(id));
    }

    public JoueurResponse update(String id, JoueurRequest r) {
        Joueur j = find(id);
        appliquer(j, r);
        return JoueurMapper.toResponse(joueurRepository.save(j));
    }

    public void delete(String id) {
        joueurRepository.delete(find(id));
    }

    private void appliquer(Joueur j, JoueurRequest r) {
        j.setNom(r.nom());
        j.setPrenom(r.prenom());
        j.setEmail(r.email());
        j.setTelephone(r.telephone());
        j.setVille(r.ville());
        j.setSportsPreferes(r.sportsPreferes() == null ? new ArrayList<>() : new ArrayList<>(r.sportsPreferes()));
        j.setNiveau(r.niveau());
        j.setPostePrefere(r.postePrefere());
    }

    private Joueur find(String id) {
        return joueurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Joueur " + id + " introuvable"));
    }
}
