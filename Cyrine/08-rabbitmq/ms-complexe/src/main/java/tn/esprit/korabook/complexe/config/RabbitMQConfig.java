package tn.esprit.korabook.complexe.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclaration de la file écoutée par ms-complexe (côté consommateur).
 * La file est durable : sa définition survit au redémarrage du broker.
 */
@Configuration
public class RabbitMQConfig {

    public static final String ANNONCE_QUEUE = "annonceQueue";
    public static final String TERRAIN_QUEUE = "terrainQueue";

    @Bean
    public Queue annonceQueue() {
        return new Queue(ANNONCE_QUEUE, true);
    }

    /** File dans laquelle ms-complexe publie : déclarée aussi ici pour que le test
     *  « consommateur arrêté » fonctionne même si le consommateur n'a jamais démarré. */
    @Bean
    public Queue terrainQueue() {
        return new Queue(TERRAIN_QUEUE, true);
    }
}
