package tn.esprit.korabook.complexe.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.korabook.complexe.dto.CatalogueMapper;
import tn.esprit.korabook.complexe.dto.TarifDto;
import tn.esprit.korabook.complexe.dto.TarifTerrainResponse;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.entity.Complexe;
import tn.esprit.korabook.complexe.entity.StatutComplexe;
import tn.esprit.korabook.complexe.entity.StatutTerrain;
import tn.esprit.korabook.complexe.entity.Tarif;
import tn.esprit.korabook.complexe.entity.Terrain;
import tn.esprit.korabook.complexe.entity.TypeJour;
import tn.esprit.korabook.complexe.exception.ResourceNotFoundException;
import tn.esprit.korabook.complexe.messaging.TerrainProducer;
import tn.esprit.korabook.complexe.repository.TerrainRepository;

@Service
@Transactional
public class TerrainService {

    private final TerrainRepository terrainRepository;
    private final TerrainProducer terrainProducer;

    public TerrainService(TerrainRepository terrainRepository, TerrainProducer terrainProducer) {
        this.terrainRepository = terrainRepository;
        this.terrainProducer = terrainProducer;
    }

    @Transactional(readOnly = true)
    public TerrainResponse getById(Long id) {
        return CatalogueMapper.toResponse(find(id));
    }

    /** Maintenance, fermeture, réouverture d'un terrain. */
    public TerrainResponse changerStatut(Long id, String statut) {
        Terrain t = find(id);
        StatutTerrain ancien = t.getStatut();
        t.setStatut(ComplexeService.parse(StatutTerrain.class, statut));

        if (ancien != t.getStatut()) {
            // Publication asynchrone dans RabbitMQ (consommée par ms-reservation)
            terrainProducer.envoyerNotification("Terrain " + t.getId() + " (" + t.getNom() + ", complexe "
                    + t.getComplexe().getNom() + ") passé de " + ancien + " à " + t.getStatut());
        }
        return CatalogueMapper.toResponse(t);
    }

    /** Remplace toute la grille tarifaire du terrain. */
    public TerrainResponse remplacerTarifs(Long id, List<TarifDto> tarifs) {
        Terrain t = find(id);
        for (TarifDto d : tarifs) {
            if (!d.heureDebut().isBefore(d.heureFin())) {
                throw new IllegalArgumentException("Plage horaire invalide : " + d.heureDebut() + " - " + d.heureFin());
            }
        }
        t.getTarifs().clear();
        tarifs.forEach(d -> t.getTarifs().add(Tarif.builder().typeJour(d.typeJour()).heureDebut(d.heureDebut())
                .heureFin(d.heureFin()).prix(d.prix()).terrain(t).build()));
        return CatalogueMapper.toResponse(t);
    }

    /**
     * Prix et disponibilité d'un créneau : appelé par ms-reservation avant de créer une réservation.
     */
    @Transactional(readOnly = true)
    public TarifTerrainResponse tarif(Long id, LocalDate date, LocalTime heure) {
        Terrain t = find(id);
        Complexe c = t.getComplexe();
        TypeJour type = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY
                ? TypeJour.WEEKEND : TypeJour.SEMAINE;
        Tarif tarif = t.getTarifs().stream()
                .filter(x -> x.getTypeJour() == type && !heure.isBefore(x.getHeureDebut()) && heure.isBefore(x.getHeureFin()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun tarif défini pour le terrain " + id + " (" + type + " à " + heure + ")"));
        boolean ouvert = !heure.isBefore(c.getHeureOuverture()) && heure.isBefore(c.getHeureFermeture());
        boolean reservable = ouvert && t.getStatut() == StatutTerrain.DISPONIBLE && c.getStatut() == StatutComplexe.ACTIF;
        return new TarifTerrainResponse(t.getId(), t.getNom(), c.getId(), c.getNom(), t.getSport().name(),
                reservable, t.getDureeCreneauMinutes(), tarif.getPrix());
    }

    private Terrain find(Long id) {
        return terrainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Terrain " + id + " introuvable"));
    }
}
