package tn.esprit.korabook.reservation.messaging;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.reservation.config.RabbitMQConfig;

/** Producteur : publie un message texte dans la file reservationQueue. */
@Service
public class ReservationProducer {

    private final RabbitTemplate rabbitTemplate;

    public ReservationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.RESERVATION_QUEUE, message);
            System.out.println("Notification envoyée à RabbitMQ : " + message);
        } catch (AmqpException e) {
            // Broker arrêté : l'opération métier (déjà enregistrée en base) n'échoue pas pour autant
            System.out.println("RabbitMQ indisponible, notification non envoyée : " + message);
        }
    }
}
