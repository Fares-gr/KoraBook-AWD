package tn.esprit.korabook.joueur.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.korabook.joueur.document.Equipe;
import tn.esprit.korabook.joueur.dto.EquipeRequest;
import tn.esprit.korabook.joueur.dto.EquipeResponse;
import tn.esprit.korabook.joueur.dto.JoueurMapper;
import tn.esprit.korabook.joueur.exception.ConflictException;
import tn.esprit.korabook.joueur.exception.ResourceNotFoundException;
import tn.esprit.korabook.joueur.repository.EquipeRepository;

@Service
public class EquipeService {

    private final EquipeRepository equipeRepository;

    public EquipeService(EquipeRepository equipeRepository) {
        this.equipeRepository = equipeRepository;
    }

    /** Le capitaine est automatiquement le premier membre. */
    public EquipeResponse create(EquipeRequest r) {
        Equipe e = Equipe.builder().nom(r.nom()).sport(r.sport()).capitaineId(r.capitaineId())
                .membres(new ArrayList<>(List.of(r.capitaineId()))).build();
        return JoueurMapper.toResponse(equipeRepository.save(e));
    }

    public List<EquipeResponse> list(String joueurId) {
        var liste = joueurId == null ? equipeRepository.findAll() : equipeRepository.findByMembresContaining(joueurId);
        return liste.stream().map(JoueurMapper::toResponse).toList();
    }

    public EquipeResponse getById(String id) {
        return JoueurMapper.toResponse(find(id));
    }

    public EquipeResponse ajouterMembre(String id, String joueurId) {
        Equipe e = find(id);
        if (e.getMembres().contains(joueurId)) {
            throw new ConflictException("Le joueur " + joueurId + " fait déjà partie de l'équipe");
        }
        e.getMembres().add(joueurId);
        return JoueurMapper.toResponse(equipeRepository.save(e));
    }

    private Equipe find(String id) {
        return equipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe " + id + " introuvable"));
    }
}
