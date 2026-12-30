package tn.esprit.korabook.complexe.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tn.esprit.korabook.complexe.messaging.TerrainProducer;

import tn.esprit.korabook.complexe.dto.ComplexeRequest;
import tn.esprit.korabook.complexe.dto.TarifDto;
import tn.esprit.korabook.complexe.dto.TerrainRequest;
import tn.esprit.korabook.complexe.entity.Sport;
import tn.esprit.korabook.complexe.entity.TypeJour;

/** Règles métier testées sur une vraie base (H2 en mémoire). */
@DataJpaTest
@ActiveProfiles("test")
@Import({ComplexeService.class, TerrainService.class})
class CatalogueServiceTest {

    @Autowired
    private ComplexeService complexes;

    @Autowired
    private TerrainService terrains;

    @MockitoBean
    private TerrainProducer terrainProducer;

    private Long terrainActif() {
        var c = complexes.create(new ComplexeRequest("Kora Arena", null, "Ariana", null, "gerant1",
                LocalTime.of(8, 0), LocalTime.of(23, 0)));
        complexes.changerStatut(c.id(), "ACTIF");
        var t = complexes.addTerrain(c.id(), new TerrainRequest("Foot 5 - A", Sport.FOOT5, false, true, 10, 60));
        terrains.remplacerTarifs(t.id(), List.of(
                new TarifDto(TypeJour.SEMAINE, LocalTime.of(8, 0), LocalTime.of(18, 0), new BigDecimal("60")),
                new TarifDto(TypeJour.SEMAINE, LocalTime.of(18, 0), LocalTime.of(23, 0), new BigDecimal("80")),
                new TarifDto(TypeJour.WEEKEND, LocalTime.of(8, 0), LocalTime.of(23, 0), new BigDecimal("90"))));
        return t.id();
    }

    @Test
    void nouveauComplexeEnAttenteDeValidation() {
        var c = complexes.create(new ComplexeRequest("Test", null, "Tunis", null, "g", LocalTime.of(8, 0), LocalTime.of(22, 0)));
        assertThat(c.statut()).isEqualTo("EN_ATTENTE_VALIDATION");
    }

    @Test
    void tarifSelonJourEtHeure() {
        Long id = terrainActif();
        LocalDate lundi = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate samedi = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        assertThat(terrains.tarif(id, lundi, LocalTime.of(10, 0)).prix()).isEqualByComparingTo("60");
        assertThat(terrains.tarif(id, lundi, LocalTime.of(20, 0)).prix()).isEqualByComparingTo("80");
        assertThat(terrains.tarif(id, samedi, LocalTime.of(20, 0)).prix()).isEqualByComparingTo("90");
        assertThat(terrains.tarif(id, lundi, LocalTime.of(20, 0)).reservable()).isTrue();
    }

    @Test
    void terrainEnMaintenanceNonReservable() {
        Long id = terrainActif();
        terrains.changerStatut(id, "MAINTENANCE");
        LocalDate lundi = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        assertThat(terrains.tarif(id, lundi, LocalTime.of(20, 0)).reservable()).isFalse();
        org.mockito.Mockito.verify(terrainProducer).envoyerNotification(org.mockito.ArgumentMatchers.contains("MAINTENANCE"));
    }
}
