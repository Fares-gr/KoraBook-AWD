package tn.esprit.korabook.joueur.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import tn.esprit.korabook.joueur.document.StatutAnnonce;
import tn.esprit.korabook.joueur.repository.AnnonceRepository;
import tn.esprit.korabook.joueur.repository.JoueurRepository;

/** HealthIndicator personnalisé (composant "communaute" de /actuator/health). */
@Component("communaute")
public class CommunauteHealthIndicator implements HealthIndicator {

    private final JoueurRepository joueurRepository;
    private final AnnonceRepository annonceRepository;

    public CommunauteHealthIndicator(JoueurRepository joueurRepository, AnnonceRepository annonceRepository) {
        this.joueurRepository = joueurRepository;
        this.annonceRepository = annonceRepository;
    }

    @Override
    public Health health() {
        try {
            return Health.up()
                    .withDetail("joueurs", joueurRepository.count())
                    .withDetail("annoncesOuvertes", annonceRepository.countByStatut(StatutAnnonce.OUVERTE))
                    .build();
        } catch (Exception e) {
            return Health.down(e).withDetail("raison", "MongoDB inaccessible").build();
        }
    }
}
