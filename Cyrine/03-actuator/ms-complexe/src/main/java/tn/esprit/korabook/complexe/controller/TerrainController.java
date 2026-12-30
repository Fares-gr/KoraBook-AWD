package tn.esprit.korabook.complexe.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import tn.esprit.korabook.complexe.dto.StatutRequest;
import tn.esprit.korabook.complexe.dto.TarifDto;
import tn.esprit.korabook.complexe.dto.TarifTerrainResponse;
import tn.esprit.korabook.complexe.dto.TerrainResponse;
import tn.esprit.korabook.complexe.service.TerrainService;

@RestController
@RequestMapping("/api/terrains")
public class TerrainController {

    private final TerrainService terrainService;

    public TerrainController(TerrainService terrainService) {
        this.terrainService = terrainService;
    }

    @GetMapping("/{id}")
    public TerrainResponse getById(@PathVariable Long id) {
        return terrainService.getById(id);
    }

    @PatchMapping("/{id}/statut")
    public TerrainResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return terrainService.changerStatut(id, request.statut());
    }

    @PutMapping("/{id}/tarifs")
    public TerrainResponse remplacerTarifs(@PathVariable Long id, @RequestBody List<@Valid TarifDto> tarifs) {
        return terrainService.remplacerTarifs(id, tarifs);
    }

    @GetMapping("/{id}/tarif")
    public TarifTerrainResponse tarif(@PathVariable Long id,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime heure) {
        return terrainService.tarif(id, date, heure);
    }
}
