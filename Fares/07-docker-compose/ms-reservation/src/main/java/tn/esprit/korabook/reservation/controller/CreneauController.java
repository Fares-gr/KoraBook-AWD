package tn.esprit.korabook.reservation.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import tn.esprit.korabook.reservation.dto.CreneauResponse;
import tn.esprit.korabook.reservation.service.ReservationService;

@RestController
@RequestMapping("/api/creneaux")
@Tag(name = "Créneaux", description = "Disponibilité des terrains")
public class CreneauController {

    private final ReservationService reservationService;

    public CreneauController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Créneaux libres et pris d'un terrain pour une date")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<CreneauResponse> creneaux(@RequestParam Long terrainId,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.creneaux(terrainId, date);
    }
}
