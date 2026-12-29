package tn.esprit.korabook.reservation.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclaration de la file écoutée par ms-reservation (côté consommateur).
 * La file est durable : sa définition survit au redémarrage du broker.
 */
@Configuration
public class RabbitMQConfig {

    public static final String TERRAIN_QUEUE = "terrainQueue";
    public static final String RESERVATION_QUEUE = "reservationQueue";

    @Bean
    public Queue terrainQueue() {
        return new Queue(TERRAIN_QUEUE, true);
    }

    /** File dans laquelle ms-reservation publie : déclarée aussi ici pour que le test
     *  « consommateur arrêté » fonctionne même si le consommateur n'a jamais démarré. */
    @Bean
    public Queue reservationQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }
}
