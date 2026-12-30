package tn.esprit.korabook.joueur.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.joueur.dto.AnnonceRequest;
import tn.esprit.korabook.joueur.dto.AnnonceResponse;
import tn.esprit.korabook.joueur.dto.MembreRequest;
import tn.esprit.korabook.joueur.service.AnnonceService;

@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @GetMapping
    public List<AnnonceResponse> list(@RequestParam(required = false) String ville,
                                      @RequestParam(required = false) String sport) {
        return annonceService.list(ville, sport);
    }

    @GetMapping("/{id}")
    public AnnonceResponse getById(@PathVariable String id) {
        return annonceService.getById(id);
    }

    @PostMapping
    public ResponseEntity<AnnonceResponse> create(@Valid @RequestBody AnnonceRequest request) {
        AnnonceResponse created = annonceService.create(request);
        return ResponseEntity.created(URI.create("/api/annonces/" + created.id())).body(created);
    }

    @PostMapping("/{id}/participants")
    public ResponseEntity<AnnonceResponse> rejoindre(@PathVariable String id, @Valid @RequestBody MembreRequest request) {
        return ResponseEntity.status(201).body(annonceService.rejoindre(id, request.joueurId()));
    }

    @DeleteMapping("/{id}/participants/{joueurId}")
    public ResponseEntity<Void> quitter(@PathVariable String id, @PathVariable String joueurId) {
        annonceService.quitter(id, joueurId);
        return ResponseEntity.noContent().build();
    }
}
