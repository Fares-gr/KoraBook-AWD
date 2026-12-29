package tn.esprit.korabook.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Méthode 1 de l'atelier : routes déclarées dans une classe de configuration.
 * - profil "static-java"  : configuration statique (URI en dur, sans Eureka)
 * - profil "dynamic-java" : configuration dynamique (lb:// via Eureka)
 * Par défaut c'est la méthode 2 (fichier .properties, profil "dynamic") qui est utilisée.
 */
@Configuration
public class JavaRoutesConfig {

    @Bean
    @Profile("static-java")
    public RouteLocator staticRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("MS-RESERVATION", r -> r.path("/api/reservations/**", "/api/creneaux/**")
                        .uri("http://localhost:8082"))
                .build();
    }

    @Bean
    @Profile("dynamic-java")
    public RouteLocator dynamicRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("MS-RESERVATION", r -> r.path("/api/reservations/**", "/api/creneaux/**")
                        .uri("lb://ms-reservation"))
                .build();
    }
}
