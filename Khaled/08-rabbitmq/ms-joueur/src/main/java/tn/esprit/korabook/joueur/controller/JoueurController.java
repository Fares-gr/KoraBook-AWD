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

import tn.esprit.korabook.joueur.dto.JoueurRequest;
import tn.esprit.korabook.joueur.dto.JoueurResponse;
import tn.esprit.korabook.joueur.service.JoueurService;

@RestController
@RequestMapping("/api/joueurs")
@Tag(name = "Joueurs", description = "Profils sportifs des joueurs")
public class JoueurController {

    private final JoueurService joueurService;

    public JoueurController(JoueurService joueurService) {
        this.joueurService = joueurService;
    }

    @Operation(summary = "Créer un profil joueur")
    @ApiResponse(responseCode = "201", description = "Profil créé")
    @ApiResponse(responseCode = "409", description = "Profil déjà existant")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PostMapping
    public ResponseEntity<JoueurResponse> create(@Valid @RequestBody JoueurRequest request) {
        JoueurResponse created = joueurService.create(request);
        return ResponseEntity.created(URI.create("/api/joueurs/" + created.id())).body(created);
    }

    @Operation(summary = "Lister les joueurs (filtre facultatif par ville)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<JoueurResponse> list(@RequestParam(required = false) String ville) {
        return joueurService.list(ville);
    }

    @Operation(summary = "Récupérer un joueur")
    @ApiResponse(responseCode = "200", description = "Joueur trouvé")
    @ApiResponse(responseCode = "404", description = "Joueur introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public JoueurResponse getById(@PathVariable String id) {
        return joueurService.getById(id);
    }

    @Operation(summary = "Modifier un profil joueur")
    @PreAuthorize("hasAnyRole('user','admin')")
    @PutMapping("/{id}")
    public JoueurResponse update(@PathVariable String id, @Valid @RequestBody JoueurRequest request) {
        return joueurService.update(id, request);
    }

    @Operation(summary = "Supprimer un joueur")
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        joueurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
