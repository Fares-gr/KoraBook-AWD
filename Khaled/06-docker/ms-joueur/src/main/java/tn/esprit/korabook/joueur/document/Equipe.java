package tn.esprit.korabook.joueur.document;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "equipes")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Equipe {

    @Id
    private String id;

    private String nom;
    private String sport;
    private String capitaineId;

    /** Identifiants des joueurs membres (liste embarquée). */
    @Builder.Default
    private List<String> membres = new ArrayList<>();
}
