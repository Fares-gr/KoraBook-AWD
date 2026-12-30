package tn.esprit.korabook.joueur.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.joueur.dto.JoueurRequest;
import tn.esprit.korabook.joueur.dto.JoueurResponse;
import tn.esprit.korabook.joueur.service.JoueurService;

@RestController
@RequestMapping("/api/joueurs")
public class JoueurController {

    private final JoueurService joueurService;

    public JoueurController(JoueurService joueurService) {
        this.joueurService = joueurService;
    }

    @PostMapping
    public ResponseEntity<JoueurResponse> create(@Valid @RequestBody JoueurRequest request) {
        JoueurResponse created = joueurService.create(request);
        return ResponseEntity.created(URI.create("/api/joueurs/" + created.id())).body(created);
    }

    @GetMapping
    public List<JoueurResponse> list(@RequestParam(required = false) String ville) {
        return joueurService.list(ville);
    }

    @GetMapping("/{id}")
    public JoueurResponse getById(@PathVariable String id) {
        return joueurService.getById(id);
    }

    @PutMapping("/{id}")
    public JoueurResponse update(@PathVariable String id, @Valid @RequestBody JoueurRequest request) {
        return joueurService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        joueurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
