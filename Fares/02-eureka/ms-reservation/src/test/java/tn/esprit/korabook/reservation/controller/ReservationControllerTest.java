package tn.esprit.korabook.reservation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.esprit.korabook.reservation.dto.ReservationResponse;
import tn.esprit.korabook.reservation.exception.ConflictException;
import tn.esprit.korabook.reservation.exception.ResourceNotFoundException;
import tn.esprit.korabook.reservation.service.ReservationService;

@WebMvcTest(ReservationController.class)
@ActiveProfiles("test")
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    private ReservationResponse exemple() {
        return new ReservationResponse(1L, "KB-20270110-00AB", 3L, "Terrain 3", "joueur1",
                LocalDate.now().plusDays(3), LocalTime.of(19, 0), LocalTime.of(20, 0),
                new BigDecimal("80.000"), new BigDecimal("24.000"), "EN_ATTENTE_PAIEMENT",
                LocalDateTime.now(), null);
    }

    @Test
    void creerUneReservationRenvoie201() throws Exception {
        when(reservationService.create(any())).thenReturn(exemple());
        String body = "{\"terrainId\":3,\"joueurId\":\"joueur1\",\"date\":\"" + LocalDate.now().plusDays(3)
                + "\",\"heureDebut\":\"19:00\"}";
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("KB-20270110-00AB"));
    }

    @Test
    void donneesInvalidesRenvoient400() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"joueurId\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.terrainId").exists());
    }

    @Test
    void creneauDejaPrisRenvoie409() throws Exception {
        when(reservationService.create(any())).thenThrow(new ConflictException("Ce créneau est déjà réservé"));
        String body = "{\"terrainId\":3,\"joueurId\":\"joueur1\",\"date\":\"" + LocalDate.now().plusDays(3)
                + "\",\"heureDebut\":\"19:00\"}";
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void reservationInconnueRenvoie404() throws Exception {
        when(reservationService.getById(99L)).thenThrow(new ResourceNotFoundException("Réservation 99 introuvable"));
        mockMvc.perform(get("/api/reservations/99"))
                .andExpect(status().isNotFound());
    }
}
