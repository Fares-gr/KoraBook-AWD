package tn.esprit.korabook.paiement.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import tn.esprit.korabook.paiement.dto.PaiementRequest;
import tn.esprit.korabook.paiement.entity.MethodePaiement;
import tn.esprit.korabook.paiement.repository.PaiementRepository;
import tn.esprit.korabook.paiement.service.PaiementService;

/** Paiement de démonstration si la base est vide (sauf pendant les tests). */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initPaiements(PaiementRepository repository, PaiementService service) {
        return args -> {
            if (repository.count() == 0) {
                service.payer(new PaiementRequest(1L, "joueur1", new BigDecimal("24.000"),
                        MethodePaiement.CARTE_BANCAIRE), "demo-1");
            }
        };
    }
}
