package tn.esprit.korabook.complexe.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.korabook.complexe.dto.CatalogueMapper;
import tn.esprit.korabook.complexe.dto.ComplexeRequest;
import tn.esprit.korabook.complexe.dto.ComplexeResponse;
import tn.esprit.korabook.complexe.dto.TerrainRequest;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.entity.Complexe;
import tn.esprit.korabook.complexe.entity.StatutComplexe;
import tn.esprit.korabook.complexe.entity.StatutTerrain;
import tn.esprit.korabook.complexe.entity.Terrain;
import tn.esprit.korabook.complexe.exception.ResourceNotFoundException;
import tn.esprit.korabook.complexe.repository.ComplexeRepository;
import tn.esprit.korabook.complexe.repository.TerrainRepository;

@Service
@Transactional
public class ComplexeService {

    private final ComplexeRepository complexeRepository;
    private final TerrainRepository terrainRepository;

    public ComplexeService(ComplexeRepository complexeRepository, TerrainRepository terrainRepository) {
        this.complexeRepository = complexeRepository;
        this.terrainRepository = terrainRepository;
    }

    @Transactional(readOnly = true)
    public List<ComplexeResponse> list(String ville) {
        List<Complexe> liste = ville == null ? complexeRepository.findAll()
                : complexeRepository.findByVilleIgnoreCase(ville);
        return liste.stream().map(CatalogueMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ComplexeResponse getById(Long id) {
        return CatalogueMapper.toResponse(find(id));
    }

    /** Un nouveau complexe attend la validation de l'administrateur. */
    public ComplexeResponse create(ComplexeRequest r) {
        verifierHoraires(r);
        Complexe c = Complexe.builder()
                .nom(r.nom()).adresse(r.adresse()).ville(r.ville()).telephone(r.telephone())
                .gerantId(r.gerantId()).heureOuverture(r.heureOuverture()).heureFermeture(r.heureFermeture())
                .statut(StatutComplexe.EN_ATTENTE_VALIDATION)
                .build();
        return CatalogueMapper.toResponse(complexeRepository.save(c));
    }

    public ComplexeResponse update(Long id, ComplexeRequest r) {
        verifierHoraires(r);
        Complexe c = find(id);
        c.setNom(r.nom());
        c.setAdresse(r.adresse());
        c.setVille(r.ville());
        c.setTelephone(r.telephone());
        c.setHeureOuverture(r.heureOuverture());
        c.setHeureFermeture(r.heureFermeture());
        return CatalogueMapper.toResponse(c);
    }

    public ComplexeResponse changerStatut(Long id, String statut) {
        Complexe c = find(id);
        c.setStatut(parse(StatutComplexe.class, statut));
        return CatalogueMapper.toResponse(c);
    }

    public void delete(Long id) {
        complexeRepository.delete(find(id));
    }

    @Transactional(readOnly = true)
    public List<TerrainResponse> terrains(Long complexeId) {
        find(complexeId);
        return terrainRepository.findByComplexeId(complexeId).stream().map(CatalogueMapper::toResponse).toList();
    }

    public TerrainResponse addTerrain(Long complexeId, TerrainRequest r) {
        Complexe c = find(complexeId);
        Terrain t = Terrain.builder()
                .nom(r.nom()).sport(r.sport()).couvert(r.couvert()).eclaire(r.eclaire())
                .capaciteJoueurs(r.capaciteJoueurs()).dureeCreneauMinutes(r.dureeCreneauMinutes())
                .statut(StatutTerrain.DISPONIBLE).complexe(c)
                .build();
        c.getTerrains().add(t);
        return CatalogueMapper.toResponse(terrainRepository.save(t));
    }

    private Complexe find(Long id) {
        return complexeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complexe " + id + " introuvable"));
    }

    private void verifierHoraires(ComplexeRequest r) {
        if (!r.heureOuverture().isBefore(r.heureFermeture())) {
            throw new IllegalArgumentException("L'heure d'ouverture doit précéder l'heure de fermeture");
        }
    }

    static <E extends Enum<E>> E parse(Class<E> type, String valeur) {
        try {
            return Enum.valueOf(type, valeur.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Valeur inconnue pour " + type.getSimpleName() + " : " + valeur);
        }
    }
}
