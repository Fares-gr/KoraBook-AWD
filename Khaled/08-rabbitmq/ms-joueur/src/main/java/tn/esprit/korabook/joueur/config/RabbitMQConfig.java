package tn.esprit.korabook.joueur.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclaration de la file écoutée par ms-joueur (côté consommateur).
 * La file est durable : sa définition survit au redémarrage du broker.
 */
@Configuration
public class RabbitMQConfig {

    public static final String PAIEMENT_QUEUE = "paiementQueue";
    public static final String ANNONCE_QUEUE = "annonceQueue";

    @Bean
    public Queue paiementQueue() {
        return new Queue(PAIEMENT_QUEUE, true);
    }

    /** File dans laquelle ms-joueur publie : déclarée aussi ici pour que le test
     *  « consommateur arrêté » fonctionne même si le consommateur n'a jamais démarré. */
    @Bean
    public Queue annonceQueue() {
        return new Queue(ANNONCE_QUEUE, true);
    }
}
