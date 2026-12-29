package tn.esprit.korabook.reservation.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tn.esprit.korabook.reservation.config.RabbitMQConfig;

/** Consommateur : reçoit les messages publiés par ms-complexe dans terrainQueue. */
@Service
public class TerrainConsumer {

    @RabbitListener(queues = RabbitMQConfig.TERRAIN_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION (ms-complexe)");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
