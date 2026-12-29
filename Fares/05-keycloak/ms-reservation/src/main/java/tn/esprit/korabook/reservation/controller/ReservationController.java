package tn.esprit.korabook.reservation.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import tn.esprit.korabook.reservation.dto.AnnulationRequest;
import tn.esprit.korabook.reservation.dto.ReservationRequest;
import tn.esprit.korabook.reservation.dto.ReservationResponse;
import tn.esprit.korabook.reservation.entity.StatutReservation;
import tn.esprit.korabook.reservation.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Réservations", description = "Cycle de vie des réservations de créneaux")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Réserver un créneau")
    @ApiResponse(responseCode = "201", description = "Réservation créée (EN_ATTENTE_PAIEMENT)")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "409", description = "Créneau déjà réservé")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse created = reservationService.create(request);
        return ResponseEntity.created(URI.create("/api/reservations/" + created.id())).body(created);
    }

    @Operation(summary = "Lister les réservations (filtre facultatif par joueur ou statut)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<ReservationResponse> list(@RequestParam(required = false) String joueurId,
                                          @RequestParam(required = false) StatutReservation statut) {
        return reservationService.list(joueurId, statut);
    }

    @Operation(summary = "Récupérer une réservation par son id")
    @ApiResponse(responseCode = "200", description = "Réservation trouvée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return reservationService.getById(id);
    }

    @Operation(summary = "Annuler une réservation (au moins 24h avant)")
    @ApiResponse(responseCode = "200", description = "Réservation annulée")
    @ApiResponse(responseCode = "409", description = "Annulation impossible")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PatchMapping("/{id}/annulation")
    public ReservationResponse annuler(@PathVariable Long id, @RequestBody(required = false) AnnulationRequest body) {
        return reservationService.annuler(id, body == null ? null : body.motif());
    }

    @Operation(summary = "Confirmer une réservation après paiement de l'acompte")
    @PreAuthorize("hasRole('admin')")
    @PatchMapping("/{id}/confirmation")
    public ReservationResponse confirmer(@PathVariable Long id) {
        return reservationService.confirmer(id);
    }

    @Operation(summary = "Supprimer une réservation")
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
