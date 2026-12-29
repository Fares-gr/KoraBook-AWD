package tn.esprit.korabook.reservation.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import tn.esprit.korabook.reservation.dto.CreneauResponse;
import tn.esprit.korabook.reservation.service.ReservationService;

@RestController
@RequestMapping("/api/creneaux")
public class CreneauController {

    private final ReservationService reservationService;

    public CreneauController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<CreneauResponse> creneaux(@RequestParam Long terrainId,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.creneaux(terrainId, date);
    }
}
