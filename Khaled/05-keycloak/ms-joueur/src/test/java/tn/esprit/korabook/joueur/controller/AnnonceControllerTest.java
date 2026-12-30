package tn.esprit.korabook.joueur.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import tn.esprit.korabook.joueur.config.SecurityConfig;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.esprit.korabook.joueur.dto.AnnonceResponse;
import tn.esprit.korabook.joueur.exception.ConflictException;
import tn.esprit.korabook.joueur.service.AnnonceService;

@WebMvcTest(AnnonceController.class)
@ActiveProfiles("test")
@Import(SecurityConfig.class)
class AnnonceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnnonceService annonceService;

    private AnnonceResponse exemple() {
        return new AnnonceResponse("a1", "joueur1", 1L, "Foot 5 - A", "Ariana", "FOOT5", LocalDate.now().plusDays(3),
                LocalTime.of(19, 0), "INTERMEDIAIRE", 2, 2, List.of(), "OUVERTE", Instant.now());
    }

    @Test
    void listerLesMatchsOuverts() throws Exception {
        when(annonceService.list("Ariana", null)).thenReturn(List.of(exemple()));
        mockMvc.perform(get("/api/annonces").param("ville", "Ariana")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].placesRestantes").value(2));
    }

    @Test
    void publierUneAnnonceRenvoie201() throws Exception {
        when(annonceService.create(any())).thenReturn(exemple());
        String body = "{\"auteurId\":\"joueur1\",\"reservationId\":1,\"terrainNom\":\"Foot 5 - A\","
                + "\"ville\":\"Ariana\",\"sport\":\"FOOT5\",\"date\":\"" + LocalDate.now().plusDays(3)
                + "\",\"heure\":\"19:00\",\"placesTotal\":2}";
        mockMvc.perform(post("/api/annonces")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void annonceSansPlacesRenvoie400() throws Exception {
        mockMvc.perform(post("/api/annonces")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"auteurId\":\"joueur1\",\"placesTotal\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.placesTotal").exists());
    }

    @Test
    void matchCompletRenvoie409() throws Exception {
        when(annonceService.rejoindre(eq("a1"), eq("joueur3"))).thenThrow(new ConflictException("Ce match est complet"));
        mockMvc.perform(post("/api/annonces/a1/participants")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"joueurId\":\"joueur3\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sansJetonRenvoie401() throws Exception {
        mockMvc.perform(get("/api/annonces"))
                .andExpect(status().isUnauthorized());
    }
}
