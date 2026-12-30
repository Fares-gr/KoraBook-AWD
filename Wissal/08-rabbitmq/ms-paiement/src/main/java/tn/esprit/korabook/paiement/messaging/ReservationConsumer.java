package tn.esprit.korabook.paiement.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.paiement.config.RabbitMQConfig;

/** Consommateur : reçoit les messages publiés par ms-reservation dans reservationQueue. */
@Service
public class ReservationConsumer {

    @RabbitListener(queues = RabbitMQConfig.RESERVATION_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION (ms-reservation)");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
