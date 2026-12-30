package tn.esprit.korabook.joueur.dto;

import jakarta.validation.constraints.NotBlank;

/** Corps pour ajouter un membre à une équipe ou un participant à une annonce. */
public record MembreRequest(@NotBlank(message = "joueurId est obligatoire") String joueurId) {
}
