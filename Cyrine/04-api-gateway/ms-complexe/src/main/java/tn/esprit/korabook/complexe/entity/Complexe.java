package tn.esprit.korabook.complexe.entity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "complexe")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Complexe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nom;

    private String adresse;

    @Column(nullable = false, length = 60)
    private String ville;

    private String telephone;

    /** Identifiant (Keycloak) du gérant propriétaire du complexe. */
    @Column(nullable = false)
    private String gerantId;

    @Column(nullable = false)
    private LocalTime heureOuverture;

    @Column(nullable = false)
    private LocalTime heureFermeture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutComplexe statut;

    @OneToMany(mappedBy = "complexe", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Terrain> terrains = new ArrayList<>();
}
