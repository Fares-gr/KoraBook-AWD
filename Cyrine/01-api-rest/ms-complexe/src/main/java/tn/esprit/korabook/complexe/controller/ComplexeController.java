package tn.esprit.korabook.complexe.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.complexe.dto.ComplexeRequest;
import tn.esprit.korabook.complexe.dto.ComplexeResponse;
import tn.esprit.korabook.complexe.dto.StatutRequest;
import tn.esprit.korabook.complexe.dto.TerrainRequest;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.service.ComplexeService;

@RestController
@RequestMapping("/api/complexes")
public class ComplexeController {

    private final ComplexeService complexeService;

    public ComplexeController(ComplexeService complexeService) {
        this.complexeService = complexeService;
    }

    @GetMapping
    public List<ComplexeResponse> list(@RequestParam(required = false) String ville) {
        return complexeService.list(ville);
    }

    @GetMapping("/{id}")
    public ComplexeResponse getById(@PathVariable Long id) {
        return complexeService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ComplexeResponse> create(@Valid @RequestBody ComplexeRequest request) {
        ComplexeResponse created = complexeService.create(request);
        return ResponseEntity.created(URI.create("/api/complexes/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ComplexeResponse update(@PathVariable Long id, @Valid @RequestBody ComplexeRequest request) {
        return complexeService.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    public ComplexeResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return complexeService.changerStatut(id, request.statut());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        complexeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/terrains")
    public List<TerrainResponse> terrains(@PathVariable Long id) {
        return complexeService.terrains(id);
    }

    @PostMapping("/{id}/terrains")
    public ResponseEntity<TerrainResponse> addTerrain(@PathVariable Long id, @Valid @RequestBody TerrainRequest request) {
        TerrainResponse created = complexeService.addTerrain(id, request);
        return ResponseEntity.created(URI.create("/api/terrains/" + created.id())).body(created);
    }
}
