package tn.esprit.korabook.paiement.health;

import java.math.BigDecimal;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import tn.esprit.korabook.paiement.entity.Paiement;
import tn.esprit.korabook.paiement.entity.StatutPaiement;
import tn.esprit.korabook.paiement.repository.PaiementRepository;

/** HealthIndicator personnalisé (composant "encaissements" de /actuator/health). */
@Component("encaissements")
public class EncaissementsHealthIndicator implements HealthIndicator {

    private final PaiementRepository paiementRepository;

    public EncaissementsHealthIndicator(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @Override
    public Health health() {
        try {
            var reussis = paiementRepository.findByStatut(StatutPaiement.REUSSI);
            BigDecimal total = reussis.stream().map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
            return Health.up()
                    .withDetail("paiementsReussis", reussis.size())
                    .withDetail("totalEncaisseTND", total)
                    .withDetail("paiementsEchoues", paiementRepository.findByStatut(StatutPaiement.ECHOUE).size())
                    .build();
        } catch (Exception e) {
            return Health.down(e).withDetail("raison", "base des paiements inaccessible").build();
        }
    }
}
