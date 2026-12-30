package tn.esprit.korabook.paiement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tn.esprit.korabook.paiement.messaging.PaiementProducer;

import tn.esprit.korabook.paiement.dto.PaiementRequest;
import tn.esprit.korabook.paiement.dto.RemboursementRequest;
import tn.esprit.korabook.paiement.entity.MethodePaiement;
import tn.esprit.korabook.paiement.exception.ConflictException;

/** Règles métier testées sur une vraie base (H2 en mémoire). */
@DataJpaTest
@ActiveProfiles("test")
@Import(PaiementService.class)
class PaiementServiceTest {

    @Autowired
    private PaiementService service;

    @MockitoBean
    private PaiementProducer paiementProducer;

    private PaiementRequest demande(long reservationId, String montant) {
        return new PaiementRequest(reservationId, "joueur1", new BigDecimal(montant), MethodePaiement.CARTE_BANCAIRE);
    }

    @Test
    void paiementReussiPuisIdempotence() {
        var premier = service.payer(demande(1, "24"), "cle-A");
        var second = service.payer(demande(1, "24"), "cle-A");
        assertThat(premier.nouveau()).isTrue();
        assertThat(premier.paiement().statut()).isEqualTo("REUSSI");
        assertThat(second.nouveau()).isFalse();
        assertThat(second.paiement().id()).isEqualTo(premier.paiement().id());
        org.mockito.Mockito.verify(paiementProducer).envoyerNotification(org.mockito.ArgumentMatchers.contains("Paiement réussi"));
    }

    @Test
    void acompteDejaPayeRefuse() {
        service.payer(demande(2, "24"), "cle-B");
        assertThatThrownBy(() -> service.payer(demande(2, "24"), "cle-C")).isInstanceOf(ConflictException.class);
    }

    @Test
    void montantAuDessusDuPlafondEchoue() {
        assertThat(service.payer(demande(3, "900"), "cle-D").paiement().statut()).isEqualTo("ECHOUE");
    }

    @Test
    void remboursementPartielPuisTotal() {
        var p = service.payer(demande(4, "30"), "cle-E").paiement();
        service.rembourser(p.id(), new RemboursementRequest(new BigDecimal("10"), "geste commercial"));
        assertThat(service.getById(p.id()).statut()).isEqualTo("PARTIELLEMENT_REMBOURSE");
        service.rembourser(p.id(), new RemboursementRequest(new BigDecimal("20"), "annulation"));
        assertThat(service.getById(p.id()).statut()).isEqualTo("REMBOURSE");
        assertThatThrownBy(() -> service.rembourser(p.id(), new RemboursementRequest(new BigDecimal("1"), "trop")))
                .isInstanceOf(ConflictException.class);
    }
}
