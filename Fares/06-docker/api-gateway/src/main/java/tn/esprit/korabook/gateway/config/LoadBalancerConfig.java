package tn.esprit.korabook.gateway.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Question 3 : appliquer l'algorithme Random uniquement à nos microservices.
 * Sans cette classe, Spring Cloud LoadBalancer utilise Round Robin (question 2.b).
 * Activée avec le profil "random-lb" pour pouvoir comparer les deux comportements.
 */
@Configuration
@Profile("random-lb")
@LoadBalancerClients({
        @LoadBalancerClient(name = "ms-reservation", configuration = RandomLoadBalancerConfig.class)
})
public class LoadBalancerConfig {
}
