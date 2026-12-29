package tn.esprit.korabook.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import tn.esprit.korabook.reservation.dto.ReservationRequest;
import tn.esprit.korabook.reservation.dto.ReservationResponse;
import tn.esprit.korabook.reservation.exception.ConflictException;
import tn.esprit.korabook.reservation.messaging.ReservationProducer;

/** Règles métier testées sur une vraie base (H2 en mémoire). */
@DataJpaTest
@ActiveProfiles("test")
@Import({ReservationService.class, ReservationServiceTest.TarifFixe.class})
class ReservationServiceTest {

    static class TarifFixe implements TarifProvider {
        @Override
        public TarifInfo getTarif(Long terrainId, LocalDate date, LocalTime heure) {
            return new TarifInfo("Terrain " + terrainId, new BigDecimal("80.000"), 60, true);
        }
    }

    @Autowired
    private ReservationService service;

    @MockitoBean
    private ReservationProducer reservationProducer;

    @Test
    void reservationCreeeEnAttenteAvecAcompteDe30Pourcent() {
        ReservationResponse created = service.create(
                new ReservationRequest(5L, "joueur1", LocalDate.now().plusDays(5), LocalTime.of(20, 0)));
        assertThat(created.statut()).isEqualTo("EN_ATTENTE_PAIEMENT");
        assertThat(created.montantAcompte()).isEqualByComparingTo("24.000");
        assertThat(created.reference()).startsWith("KB-");
        org.mockito.Mockito.verify(reservationProducer).envoyerNotification(org.mockito.ArgumentMatchers.contains(created.reference()));
    }

    @Test
    void doubleReservationRefusee() {
        LocalDate date = LocalDate.now().plusDays(5);
        service.create(new ReservationRequest(6L, "joueur1", date, LocalTime.of(18, 0)));
        assertThatThrownBy(() -> service.create(new ReservationRequest(6L, "joueur2", date, LocalTime.of(18, 0))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void creneauxDeLaJournee() {
        LocalDate date = LocalDate.now().plusDays(6);
        service.create(new ReservationRequest(7L, "joueur1", date, LocalTime.of(9, 0)));
        var creneaux = service.creneaux(7L, date);
        assertThat(creneaux).hasSize(15);
        assertThat(creneaux.get(1).libre()).isFalse();
        assertThat(creneaux.get(0).libre()).isTrue();
    }
}
