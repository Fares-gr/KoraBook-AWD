package tn.esprit.korabook.joueur.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import tn.esprit.korabook.joueur.document.Niveau;

public record JoueurRequest(
        @NotBlank(message = "keycloakId est obligatoire") String keycloakId,
        @NotBlank(message = "le nom est obligatoire") String nom,
        @NotBlank(message = "le prénom est obligatoire") String prenom,
        @Email(message = "email invalide") String email,
        String telephone,
        @NotBlank(message = "la ville est obligatoire") String ville,
        List<String> sportsPreferes,
        @NotNull(message = "le niveau est obligatoire") Niveau niveau,
        String postePrefere) {
}
