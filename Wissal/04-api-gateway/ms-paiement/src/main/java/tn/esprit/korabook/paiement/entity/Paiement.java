package tn.esprit.korabook.paiement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Paiement de l'acompte d'une réservation. reservationId référence une réservation de
 * ms-reservation (identifiant, pas de clé étrangère : chaque service a sa propre base).
 */
@Entity
@Table(name = "paiement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reservationId;

    @Column(nullable = false)
    private String joueurId;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MethodePaiement methode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutPaiement statut;

    /** Référence renvoyée par le prestataire de paiement (simulé). */
    private String referenceTransaction;

    /** Clé d'idempotence : la même requête envoyée deux fois ne débite qu'une fois. */
    @Column(nullable = false, unique = true, length = 64)
    private String cleIdempotence;

    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "paiement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Remboursement> remboursements = new ArrayList<>();

    public BigDecimal montantRembourse() {
        return remboursements.stream().map(Remboursement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
