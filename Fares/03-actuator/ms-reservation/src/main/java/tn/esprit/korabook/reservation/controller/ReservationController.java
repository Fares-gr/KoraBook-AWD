package tn.esprit.korabook.reservation.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.reservation.dto.AnnulationRequest;
import tn.esprit.korabook.reservation.dto.ReservationRequest;
import tn.esprit.korabook.reservation.dto.ReservationResponse;
import tn.esprit.korabook.reservation.entity.StatutReservation;
import tn.esprit.korabook.reservation.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse created = reservationService.create(request);
        return ResponseEntity.created(URI.create("/api/reservations/" + created.id())).body(created);
    }

    @GetMapping
    public List<ReservationResponse> list(@RequestParam(required = false) String joueurId,
                                          @RequestParam(required = false) StatutReservation statut) {
        return reservationService.list(joueurId, statut);
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return reservationService.getById(id);
    }

    @PatchMapping("/{id}/annulation")
    public ReservationResponse annuler(@PathVariable Long id, @RequestBody(required = false) AnnulationRequest body) {
        return reservationService.annuler(id, body == null ? null : body.motif());
    }

    @PatchMapping("/{id}/confirmation")
    public ReservationResponse confirmer(@PathVariable Long id) {
        return reservationService.confirmer(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
