package tn.esprit.korabook.joueur.dto;

import java.util.List;

public record EquipeResponse(String id, String nom, String sport, String capitaineId, List<String> membres) {
}
