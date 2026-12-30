package tn.esprit.korabook.gateway.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

/** Bonus : réponses de repli quand le circuit breaker d'une route est ouvert. */
@RestController
public class FallbackController {
    @GetMapping("/fallback/complexe")
    public Mono<ResponseEntity<Map<String, Object>>> complexeFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "message", "Service Complexes temporairement indisponible, réessayez plus tard",
                "service", "ms-complexe",
                "degraded", true)));
    }
}
