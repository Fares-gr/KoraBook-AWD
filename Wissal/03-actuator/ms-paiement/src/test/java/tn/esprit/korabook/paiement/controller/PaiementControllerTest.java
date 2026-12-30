package tn.esprit.korabook.paiement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.esprit.korabook.paiement.dto.PaiementResponse;
import tn.esprit.korabook.paiement.dto.ResultatPaiement;
import tn.esprit.korabook.paiement.exception.ResourceNotFoundException;
import tn.esprit.korabook.paiement.service.PaiementService;

@WebMvcTest(PaiementController.class)
@ActiveProfiles("test")
class PaiementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaiementService paiementService;

    private static final String BODY = "{\"reservationId\":1,\"joueurId\":\"joueur1\",\"montant\":24,"
            + "\"methode\":\"CARTE_BANCAIRE\"}";

    private PaiementResponse exemple() {
        return new PaiementResponse(1L, 1L, "joueur1", new BigDecimal("24.000"), "TND", "CARTE_BANCAIRE",
                "REUSSI", "TX-1A2B3C4D", LocalDateTime.now(), BigDecimal.ZERO);
    }

    @Test
    void premierPaiementRenvoie201() throws Exception {
        when(paiementService.payer(any(), eq("cle-1"))).thenReturn(new ResultatPaiement(exemple(), true));
        mockMvc.perform(post("/api/paiements")
                        .header("Idempotency-Key", "cle-1")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("REUSSI"));
    }

    @Test
    void memeCleIdempotenceRenvoie200() throws Exception {
        when(paiementService.payer(any(), eq("cle-1"))).thenReturn(new ResultatPaiement(exemple(), false));
        mockMvc.perform(post("/api/paiements")
                        .header("Idempotency-Key", "cle-1")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void sansReservationRenvoie400() throws Exception {
        mockMvc.perform(post("/api/paiements")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"joueurId\":\"joueur1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.reservationId").exists());
    }

    @Test
    void paiementInconnuRenvoie404() throws Exception {
        when(paiementService.getById(9L)).thenThrow(new ResourceNotFoundException("Paiement 9 introuvable"));
        mockMvc.perform(get("/api/paiements/9"))
                .andExpect(status().isNotFound());
    }
}
