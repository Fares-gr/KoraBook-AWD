package tn.esprit.korabook.paiement.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.paiement.dto.PaiementRequest;
import tn.esprit.korabook.paiement.dto.PaiementResponse;
import tn.esprit.korabook.paiement.dto.RemboursementRequest;
import tn.esprit.korabook.paiement.dto.RemboursementResponse;
import tn.esprit.korabook.paiement.dto.ResultatPaiement;
import tn.esprit.korabook.paiement.service.PaiementService;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @PostMapping
    public ResponseEntity<PaiementResponse> payer(@Valid @RequestBody PaiementRequest request,
                                                  @RequestHeader(value = "Idempotency-Key", required = false) String cle) {
        ResultatPaiement resultat = paiementService.payer(request, cle);
        if (!resultat.nouveau()) {
            return ResponseEntity.ok(resultat.paiement());
        }
        return ResponseEntity.created(URI.create("/api/paiements/" + resultat.paiement().id())).body(resultat.paiement());
    }

    @GetMapping
    public List<PaiementResponse> list(@RequestParam(required = false) Long reservationId,
                                       @RequestParam(required = false) String joueurId) {
        return paiementService.list(reservationId, joueurId);
    }

    @GetMapping("/{id}")
    public PaiementResponse getById(@PathVariable Long id) {
        return paiementService.getById(id);
    }

    @PostMapping("/{id}/remboursements")
    public ResponseEntity<RemboursementResponse> rembourser(@PathVariable Long id,
                                                            @Valid @RequestBody RemboursementRequest request) {
        RemboursementResponse r = paiementService.rembourser(id, request);
        return ResponseEntity.created(URI.create("/api/paiements/" + id + "/remboursements/" + r.id())).body(r);
    }

    @GetMapping("/{id}/remboursements")
    public List<RemboursementResponse> remboursements(@PathVariable Long id) {
        return paiementService.remboursements(id);
    }
}
