package tn.esprit.korabook.complexe.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import tn.esprit.korabook.complexe.dto.ComplexeRequest;
import tn.esprit.korabook.complexe.dto.ComplexeResponse;
import tn.esprit.korabook.complexe.dto.StatutRequest;
import tn.esprit.korabook.complexe.dto.TerrainRequest;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.service.ComplexeService;

@RestController
@RequestMapping("/api/complexes")
@Tag(name = "Complexes", description = "Catalogue des complexes sportifs")
public class ComplexeController {

    private final ComplexeService complexeService;

    public ComplexeController(ComplexeService complexeService) {
        this.complexeService = complexeService;
    }

    @Operation(summary = "Lister les complexes (filtre facultatif par ville)")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping
    public List<ComplexeResponse> list(@RequestParam(required = false) String ville) {
        return complexeService.list(ville);
    }

    @Operation(summary = "Récupérer un complexe")
    @ApiResponse(responseCode = "200", description = "Complexe trouvé")
    @ApiResponse(responseCode = "404", description = "Complexe introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public ComplexeResponse getById(@PathVariable Long id) {
        return complexeService.getById(id);
    }

    @Operation(summary = "Créer un complexe (statut EN_ATTENTE_VALIDATION)")
    @ApiResponse(responseCode = "201", description = "Complexe créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public ResponseEntity<ComplexeResponse> create(@Valid @RequestBody ComplexeRequest request) {
        ComplexeResponse created = complexeService.create(request);
        return ResponseEntity.created(URI.create("/api/complexes/" + created.id())).body(created);
    }

    @Operation(summary = "Modifier un complexe")
    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    public ComplexeResponse update(@PathVariable Long id, @Valid @RequestBody ComplexeRequest request) {
        return complexeService.update(id, request);
    }

    @Operation(summary = "Valider ou suspendre un complexe (ACTIF, SUSPENDU)")
    @PreAuthorize("hasRole('admin')")
    @PatchMapping("/{id}/statut")
    public ComplexeResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return complexeService.changerStatut(id, request.statut());
    }

    @Operation(summary = "Supprimer un complexe et ses terrains")
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        complexeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Terrains d'un complexe")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}/terrains")
    public List<TerrainResponse> terrains(@PathVariable Long id) {
        return complexeService.terrains(id);
    }

    @Operation(summary = "Ajouter un terrain à un complexe")
    @ApiResponse(responseCode = "201", description = "Terrain créé")
    @PreAuthorize("hasRole('admin')")
    @PostMapping("/{id}/terrains")
    public ResponseEntity<TerrainResponse> addTerrain(@PathVariable Long id, @Valid @RequestBody TerrainRequest request) {
        TerrainResponse created = complexeService.addTerrain(id, request);
        return ResponseEntity.created(URI.create("/api/terrains/" + created.id())).body(created);
    }
}
