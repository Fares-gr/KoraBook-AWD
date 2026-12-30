package tn.esprit.korabook.joueur.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import tn.esprit.korabook.joueur.dto.AnnonceRequest;
import tn.esprit.korabook.joueur.dto.AnnonceResponse;
import tn.esprit.korabook.joueur.dto.MembreRequest;
import tn.esprit.korabook.joueur.service.AnnonceService;

@RestController
@RequestMapping("/api/annonces")
@Tag(name = "Annonces", description = "Matchs à compléter : il manque des joueurs")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @Operation(summary = "Matchs ouverts (filtre par ville et sport)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<AnnonceResponse> list(@RequestParam(required = false) String ville,
                                      @RequestParam(required = false) String sport) {
        return annonceService.list(ville, sport);
    }

    @Operation(summary = "Récupérer une annonce")
    @ApiResponse(responseCode = "200", description = "Annonce trouvée")
    @ApiResponse(responseCode = "404", description = "Annonce introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public AnnonceResponse getById(@PathVariable String id) {
        return annonceService.getById(id);
    }

    @Operation(summary = "Publier une annonce « il manque N joueurs »")
    @ApiResponse(responseCode = "201", description = "Annonce publiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping
    public ResponseEntity<AnnonceResponse> create(@Valid @RequestBody AnnonceRequest request) {
        AnnonceResponse created = annonceService.create(request);
        return ResponseEntity.created(URI.create("/api/annonces/" + created.id())).body(created);
    }

    @Operation(summary = "Rejoindre un match")
    @ApiResponse(responseCode = "201", description = "Inscription enregistrée")
    @ApiResponse(responseCode = "409", description = "Match complet ou déjà inscrit")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping("/{id}/participants")
    public ResponseEntity<AnnonceResponse> rejoindre(@PathVariable String id, @Valid @RequestBody MembreRequest request) {
        return ResponseEntity.status(201).body(annonceService.rejoindre(id, request.joueurId()));
    }

    @Operation(summary = "Quitter un match")
    @PreAuthorize("hasAnyRole('user','admin')")
    @DeleteMapping("/{id}/participants/{joueurId}")
    public ResponseEntity<Void> quitter(@PathVariable String id, @PathVariable String joueurId) {
        annonceService.quitter(id, joueurId);
        return ResponseEntity.noContent().build();
    }
}
