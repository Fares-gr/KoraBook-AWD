package tn.esprit.korabook.reservation.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Une réservation d'un créneau sur un terrain.
 * terrainId et joueurId ne sont PAS des clés étrangères : le terrain appartient à
 * ms-complexe et le joueur à Keycloak / ms-joueur. On garde une copie figée du nom
 * du terrain et du prix au moment de la réservation.
 */
@Entity
@Table(name = "reservation")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @Column(nullable = false)
    private Long terrainId;

    private String terrainNom;

    @Column(nullable = false)
    private String joueurId;

    @Column(nullable = false)
    private LocalDate dateReservation;

    @Column(nullable = false)
    private LocalTime heureDebut;

    @Column(nullable = false)
    private LocalTime heureFin;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal montantTotal;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal montantAcompte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutReservation statut;

    private LocalDateTime dateCreation;

    private String motifAnnulation;
}
