package tn.esprit.korabook.complexe.config;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import tn.esprit.korabook.complexe.dto.ComplexeRequest;
import tn.esprit.korabook.complexe.dto.TarifDto;
import tn.esprit.korabook.complexe.dto.TerrainRequest;
import tn.esprit.korabook.complexe.entity.Sport;
import tn.esprit.korabook.complexe.entity.TypeJour;
import tn.esprit.korabook.complexe.repository.ComplexeRepository;
import tn.esprit.korabook.complexe.service.ComplexeService;
import tn.esprit.korabook.complexe.service.TerrainService;

/** Données de démonstration : 2 complexes actifs avec terrains et tarifs (sauf pendant les tests). */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initCatalogue(ComplexeRepository repository, ComplexeService complexes, TerrainService terrains) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            List<TarifDto> grille = List.of(
                    new TarifDto(TypeJour.SEMAINE, LocalTime.of(8, 0), LocalTime.of(18, 0), new BigDecimal("60")),
                    new TarifDto(TypeJour.SEMAINE, LocalTime.of(18, 0), LocalTime.of(23, 0), new BigDecimal("80")),
                    new TarifDto(TypeJour.WEEKEND, LocalTime.of(8, 0), LocalTime.of(23, 0), new BigDecimal("90")));
            var c1 = complexes.create(new ComplexeRequest("Kora Arena", "Rue du Lac", "Ariana", "71000000",
                    "gerant1", LocalTime.of(8, 0), LocalTime.of(23, 0)));
            complexes.changerStatut(c1.id(), "ACTIF");
            var t1 = complexes.addTerrain(c1.id(), new TerrainRequest("Foot 5 - A", Sport.FOOT5, false, true, 10, 60));
            var t2 = complexes.addTerrain(c1.id(), new TerrainRequest("Padel 1", Sport.PADEL, true, true, 4, 60));
            terrains.remplacerTarifs(t1.id(), grille);
            terrains.remplacerTarifs(t2.id(), grille);
            var c2 = complexes.create(new ComplexeRequest("Soukra Five", "Route de la Soukra", "Ariana",
                    "71000001", "gerant2", LocalTime.of(9, 0), LocalTime.of(0, 0).minusMinutes(1)));
            complexes.changerStatut(c2.id(), "ACTIF");
            var t3 = complexes.addTerrain(c2.id(), new TerrainRequest("Foot 5 - Couvert", Sport.FOOT5, true, true, 10, 60));
            terrains.remplacerTarifs(t3.id(), grille);
        };
    }
}
