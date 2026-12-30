package tn.esprit.korabook.complexe.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.esprit.korabook.complexe.dto.ComplexeResponse;
import tn.esprit.korabook.complexe.exception.ResourceNotFoundException;
import tn.esprit.korabook.complexe.service.ComplexeService;

@WebMvcTest(ComplexeController.class)
@ActiveProfiles("test")
class ComplexeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplexeService complexeService;

    private ComplexeResponse exemple() {
        return new ComplexeResponse(1L, "Kora Arena", "Rue du Lac", "Ariana", "71000000", "gerant1",
                LocalTime.of(8, 0), LocalTime.of(23, 0), "ACTIF", 2);
    }

    @Test
    void listerLesComplexesRenvoie200() throws Exception {
        when(complexeService.list(null)).thenReturn(List.of(exemple()));
        mockMvc.perform(get("/api/complexes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Kora Arena"));
    }

    @Test
    void creerUnComplexeRenvoie201() throws Exception {
        when(complexeService.create(any())).thenReturn(exemple());
        String body = "{\"nom\":\"Kora Arena\",\"ville\":\"Ariana\",\"gerantId\":\"gerant1\","
                + "\"heureOuverture\":\"08:00\",\"heureFermeture\":\"23:00\"}";
        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void complexeSansNomRenvoie400() throws Exception {
        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ville\":\"Ariana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.nom").exists());
    }

    @Test
    void complexeInconnuRenvoie404() throws Exception {
        when(complexeService.getById(9L)).thenThrow(new ResourceNotFoundException("Complexe 9 introuvable"));
        mockMvc.perform(get("/api/complexes/9"))
                .andExpect(status().isNotFound());
    }
}
