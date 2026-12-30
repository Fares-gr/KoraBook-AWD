package tn.esprit.korabook.complexe.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import tn.esprit.korabook.complexe.dto.StatutRequest;
import tn.esprit.korabook.complexe.dto.TarifDto;
import tn.esprit.korabook.complexe.dto.TarifTerrainResponse;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.service.TerrainService;

@RestController
@RequestMapping("/api/terrains")
@Tag(name = "Terrains", description = "Terrains, statuts et grilles tarifaires")
public class TerrainController {

    private final TerrainService terrainService;

    public TerrainController(TerrainService terrainService) {
        this.terrainService = terrainService;
    }

    @Operation(summary = "Récupérer un terrain avec ses tarifs")
    @ApiResponse(responseCode = "200", description = "Terrain trouvé")
    @ApiResponse(responseCode = "404", description = "Terrain introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}")
    public TerrainResponse getById(@PathVariable Long id) {
        return terrainService.getById(id);
    }

    @Operation(summary = "Changer le statut d'un terrain (DISPONIBLE, MAINTENANCE, FERME)")
    @PreAuthorize("hasRole('admin')")
    @PatchMapping("/{id}/statut")
    public TerrainResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return terrainService.changerStatut(id, request.statut());
    }

    @Operation(summary = "Remplacer la grille tarifaire d'un terrain")
    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}/tarifs")
    public TerrainResponse remplacerTarifs(@PathVariable Long id, @RequestBody List<@Valid TarifDto> tarifs) {
        return terrainService.remplacerTarifs(id, tarifs);
    }

    @Operation(summary = "Prix et disponibilité d'un créneau (utilisé par ms-reservation)")
    @ApiResponse(responseCode = "200", description = "Tarif trouvé")
    @ApiResponse(responseCode = "404", description = "Terrain ou tarif introuvable")
    @PreAuthorize("hasAnyRole('user','admin')")
    @GetMapping("/{id}/tarif")
    public TarifTerrainResponse tarif(@PathVariable Long id,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime heure) {
        return terrainService.tarif(id, date, heure);
    }
}
