package tn.esprit.korabook.paiement.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import tn.esprit.korabook.paiement.dto.PaiementRequest;
import tn.esprit.korabook.paiement.dto.PaiementResponse;
import tn.esprit.korabook.paiement.dto.RemboursementRequest;
import tn.esprit.korabook.paiement.dto.RemboursementResponse;
import tn.esprit.korabook.paiement.dto.ResultatPaiement;
import tn.esprit.korabook.paiement.service.PaiementService;

@RestController
@RequestMapping("/api/paiements")
@Tag(name = "Paiements", description = "Acomptes et remboursements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @Operation(summary = "Payer l'acompte d'une réservation")
    @ApiResponse(responseCode = "201", description = "Paiement enregistré (REUSSI ou ECHOUE)")
    @ApiResponse(responseCode = "200", description = "Même Idempotency-Key : paiement déjà traité, aucun nouveau débit")
    @ApiResponse(responseCode = "409", description = "Acompte déjà payé")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping
    public ResponseEntity<PaiementResponse> payer(@Valid @RequestBody PaiementRequest request,
                                                  @RequestHeader(value = "Idempotency-Key", required = false) String cle) {
        ResultatPaiement resultat = paiementService.payer(request, cle);
        if (!resultat.nouveau()) {
            return ResponseEntity.ok(resultat.paiement());
        }
        return ResponseEntity.created(URI.create("/api/paiements/" + resultat.paiement().id())).body(resultat.paiement());
    }

    @Operation(summary = "Lister les paiements (filtre par réservation ou joueur)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<PaiementResponse> list(@RequestParam(required = false) Long reservationId,
                                       @RequestParam(required = false) String joueurId) {
        return paiementService.list(reservationId, joueurId);
    }

    @Operation(summary = "Récupérer un paiement")
    @ApiResponse(responseCode = "200", description = "Paiement trouvé")
    @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public PaiementResponse getById(@PathVariable Long id) {
        return paiementService.getById(id);
    }

    @Operation(summary = "Rembourser tout ou partie d'un paiement")
    @ApiResponse(responseCode = "201", description = "Remboursement effectué")
    @ApiResponse(responseCode = "409", description = "Paiement non remboursable ou montant trop élevé")
    @PreAuthorize("hasRole('admin')")
    @PostMapping("/{id}/remboursements")
    public ResponseEntity<RemboursementResponse> rembourser(@PathVariable Long id,
                                                            @Valid @RequestBody RemboursementRequest request) {
        RemboursementResponse r = paiementService.rembourser(id, request);
        return ResponseEntity.created(URI.create("/api/paiements/" + id + "/remboursements/" + r.id())).body(r);
    }

    @Operation(summary = "Remboursements d'un paiement")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}/remboursements")
    public List<RemboursementResponse> remboursements(@PathVariable Long id) {
        return paiementService.remboursements(id);
    }
}
