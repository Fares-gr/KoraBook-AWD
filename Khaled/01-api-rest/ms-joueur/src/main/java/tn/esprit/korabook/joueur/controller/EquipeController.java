package tn.esprit.korabook.joueur.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.joueur.dto.EquipeRequest;
import tn.esprit.korabook.joueur.dto.EquipeResponse;
import tn.esprit.korabook.joueur.dto.MembreRequest;
import tn.esprit.korabook.joueur.service.EquipeService;

@RestController
@RequestMapping("/api/equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @PostMapping
    public ResponseEntity<EquipeResponse> create(@Valid @RequestBody EquipeRequest request) {
        EquipeResponse created = equipeService.create(request);
        return ResponseEntity.created(URI.create("/api/equipes/" + created.id())).body(created);
    }

    @GetMapping
    public List<EquipeResponse> list(@RequestParam(required = false) String joueurId) {
        return equipeService.list(joueurId);
    }

    @GetMapping("/{id}")
    public EquipeResponse getById(@PathVariable String id) {
        return equipeService.getById(id);
    }

    @PostMapping("/{id}/membres")
    public ResponseEntity<EquipeResponse> ajouterMembre(@PathVariable String id, @Valid @RequestBody MembreRequest request) {
        return ResponseEntity.status(201).body(equipeService.ajouterMembre(id, request.joueurId()));
    }
}
