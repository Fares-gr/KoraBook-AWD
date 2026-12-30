package tn.esprit.korabook.joueur.document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Profil sportif d'un joueur. L'identité (login, mot de passe, rôles) reste dans Keycloak. */
@Document(collection = "joueurs")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Joueur {

    @Id
    private String id;

    /** Identifiant Keycloak (sub) : lien avec l'identité. */
    @Indexed(unique = true)
    private String keycloakId;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String ville;

    @Builder.Default
    private List<String> sportsPreferes = new ArrayList<>();

    private Niveau niveau;
    private String postePrefere;

    @Builder.Default
    private Fiabilite fiabilite = new Fiabilite();

    private Instant dateInscription;
}
