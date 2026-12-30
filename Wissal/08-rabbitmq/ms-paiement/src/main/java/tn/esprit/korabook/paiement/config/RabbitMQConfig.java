package tn.esprit.korabook.paiement.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclaration de la file écoutée par ms-paiement (côté consommateur).
 * La file est durable : sa définition survit au redémarrage du broker.
 */
@Configuration
public class RabbitMQConfig {

    public static final String RESERVATION_QUEUE = "reservationQueue";
    public static final String PAIEMENT_QUEUE = "paiementQueue";

    @Bean
    public Queue reservationQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }

    /** File dans laquelle ms-paiement publie : déclarée aussi ici pour que le test
     *  « consommateur arrêté » fonctionne même si le consommateur n'a jamais démarré. */
    @Bean
    public Queue paiementQueue() {
        return new Queue(PAIEMENT_QUEUE, true);
    }
}
