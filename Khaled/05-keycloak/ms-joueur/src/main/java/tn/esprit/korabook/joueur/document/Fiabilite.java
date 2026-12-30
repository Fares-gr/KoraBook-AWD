package tn.esprit.korabook.joueur.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Sous-document embarqué dans le joueur : score de fiabilité (présences / absences). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fiabilite {
    private int reservationsHonorees;
    private int absences;
    private int score = 100;
}
