package tn.esprit.korabook.reservation.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Affiche dans la console le port de l'instance qui traite chaque requête /api/**.
 * Avec 2 instances (8xxx et 9xxx), on voit dans quel ordre la Gateway les choisit.
 */
@Component
public class InstanceLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(InstanceLogFilter.class);

    @Value("${server.port}")
    private String port;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        log.info("[instance :{}] {} {}", port, request.getMethod(), request.getRequestURI());
        chain.doFilter(request, response);
    }
}
