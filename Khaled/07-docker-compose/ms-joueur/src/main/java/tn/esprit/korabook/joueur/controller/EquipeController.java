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

import tn.esprit.korabook.joueur.dto.EquipeRequest;
import tn.esprit.korabook.joueur.dto.EquipeResponse;
import tn.esprit.korabook.joueur.dto.MembreRequest;
import tn.esprit.korabook.joueur.service.EquipeService;

@RestController
@RequestMapping("/api/equipes")
@Tag(name = "Équipes", description = "Équipes de joueurs")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @Operation(summary = "Créer une équipe (le capitaine en est membre)")
    @ApiResponse(responseCode = "201", description = "Équipe créée")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping
    public ResponseEntity<EquipeResponse> create(@Valid @RequestBody EquipeRequest request) {
        EquipeResponse created = equipeService.create(request);
        return ResponseEntity.created(URI.create("/api/equipes/" + created.id())).body(created);
    }

    @Operation(summary = "Lister les équipes (filtre facultatif par joueur membre)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<EquipeResponse> list(@RequestParam(required = false) String joueurId) {
        return equipeService.list(joueurId);
    }

    @Operation(summary = "Récupérer une équipe")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public EquipeResponse getById(@PathVariable String id) {
        return equipeService.getById(id);
    }

    @Operation(summary = "Ajouter un membre")
    @ApiResponse(responseCode = "201", description = "Membre ajouté")
    @ApiResponse(responseCode = "409", description = "Déjà membre")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping("/{id}/membres")
    public ResponseEntity<EquipeResponse> ajouterMembre(@PathVariable String id, @Valid @RequestBody MembreRequest request) {
        return ResponseEntity.status(201).body(equipeService.ajouterMembre(id, request.joueurId()));
    }
}
