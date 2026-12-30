package tn.esprit.korabook.complexe.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import tn.esprit.korabook.complexe.entity.StatutComplexe;
import tn.esprit.korabook.complexe.entity.StatutTerrain;
import tn.esprit.korabook.complexe.repository.ComplexeRepository;
import tn.esprit.korabook.complexe.repository.TerrainRepository;

/**
 * HealthIndicator personnalisé (composant "catalogue" de /actuator/health) :
 * le service est DOWN si la base ne répond pas, et indique combien de terrains sont réservables.
 */
@Component("catalogue")
public class CatalogueHealthIndicator implements HealthIndicator {

    private final ComplexeRepository complexeRepository;
    private final TerrainRepository terrainRepository;

    public CatalogueHealthIndicator(ComplexeRepository complexeRepository, TerrainRepository terrainRepository) {
        this.complexeRepository = complexeRepository;
        this.terrainRepository = terrainRepository;
    }

    @Override
    public Health health() {
        try {
            return Health.up()
                    .withDetail("complexesActifs", complexeRepository.countByStatut(StatutComplexe.ACTIF))
                    .withDetail("terrainsDisponibles", terrainRepository.countByStatut(StatutTerrain.DISPONIBLE))
                    .withDetail("terrainsEnMaintenance", terrainRepository.countByStatut(StatutTerrain.MAINTENANCE))
                    .build();
        } catch (Exception e) {
            return Health.down(e).withDetail("raison", "catalogue inaccessible").build();
        }
    }
}
