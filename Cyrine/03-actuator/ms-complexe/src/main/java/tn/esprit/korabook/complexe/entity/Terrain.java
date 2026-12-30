package tn.esprit.korabook.complexe.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "terrain")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sport sport;

    private boolean couvert;
    private boolean eclaire;
    private Integer capaciteJoueurs;

    /** Durée d'un créneau réservable (60 ou 90 minutes). */
    private Integer dureeCreneauMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutTerrain statut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complexe_id")
    private Complexe complexe;

    @OneToMany(mappedBy = "terrain", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Tarif> tarifs = new ArrayList<>();
}
