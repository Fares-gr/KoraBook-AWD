package tn.esprit.korabook.joueur.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.joueur.config.RabbitMQConfig;

/** Consommateur : reçoit les messages publiés par ms-paiement dans paiementQueue. */
@Service
public class PaiementConsumer {

    @RabbitListener(queues = RabbitMQConfig.PAIEMENT_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION (ms-paiement)");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
