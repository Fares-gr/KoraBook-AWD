package tn.esprit.korabook.joueur.messaging;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.joueur.config.RabbitMQConfig;

/** Producteur : publie un message texte dans la file annonceQueue. */
@Service
public class AnnonceProducer {

    private final RabbitTemplate rabbitTemplate;

    public AnnonceProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.ANNONCE_QUEUE, message);
            System.out.println("Notification envoyée à RabbitMQ : " + message);
        } catch (AmqpException e) {
            // Broker arrêté : l'opération métier (déjà enregistrée en base) n'échoue pas pour autant
            System.out.println("RabbitMQ indisponible, notification non envoyée : " + message);
        }
    }
}
