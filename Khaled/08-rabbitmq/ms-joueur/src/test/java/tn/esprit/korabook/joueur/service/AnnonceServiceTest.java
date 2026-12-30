package tn.esprit.korabook.joueur.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import tn.esprit.korabook.joueur.document.Annonce;
import tn.esprit.korabook.joueur.document.StatutAnnonce;
import tn.esprit.korabook.joueur.exception.ConflictException;
import tn.esprit.korabook.joueur.messaging.AnnonceProducer;
import tn.esprit.korabook.joueur.repository.AnnonceRepository;

/** Règles métier des annonces (test unitaire, MongoDB simulée avec Mockito). */
class AnnonceServiceTest {

    private final AnnonceRepository repository = mock(AnnonceRepository.class);

    private final AnnonceProducer producer = mock(AnnonceProducer.class);

    private final AnnonceService service = new AnnonceService(repository, producer);

    private Annonce annonce(int places) {
        Annonce a = Annonce.builder().id("a1").auteurId("joueur1").reservationId(1L).terrainNom("Foot 5 - A")
                .ville("Ariana").sport("FOOT5").date(LocalDate.now().plusDays(2)).heure(LocalTime.of(19, 0))
                .placesTotal(places).placesRestantes(places).participants(new ArrayList<>())
                .statut(StatutAnnonce.OUVERTE).build();
        when(repository.findById("a1")).thenReturn(Optional.of(a));
        when(repository.save(any(Annonce.class))).thenAnswer(inv -> inv.getArgument(0));
        return a;
    }

    @Test
    void dernierePlacePrisePasseEnComplete() {
        annonce(1);
        var resultat = service.rejoindre("a1", "joueur2");
        assertThat(resultat.statut()).isEqualTo("COMPLETE");
        assertThat(resultat.placesRestantes()).isZero();
    }

    @Test
    void matchCompletRefuse() {
        annonce(1);
        service.rejoindre("a1", "joueur2");
        assertThatThrownBy(() -> service.rejoindre("a1", "joueur3")).isInstanceOf(ConflictException.class);
    }

    @Test
    void lAuteurNePeutPasRejoindreSonPropreMatch() {
        annonce(2);
        assertThatThrownBy(() -> service.rejoindre("a1", "joueur1")).isInstanceOf(ConflictException.class);
    }
}
