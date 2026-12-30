package tn.esprit.korabook.complexe.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.complexe.config.RabbitMQConfig;

/** Consommateur : reçoit les messages publiés par ms-joueur dans annonceQueue. */
@Service
public class AnnonceConsumer {

    @RabbitListener(queues = RabbitMQConfig.ANNONCE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION (ms-joueur)");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
