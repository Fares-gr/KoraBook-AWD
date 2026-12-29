package tn.esprit.korabook.reservation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.korabook.reservation.dto.CreneauResponse;
import tn.esprit.korabook.reservation.dto.ReservationMapper;
import tn.esprit.korabook.reservation.dto.ReservationRequest;
import tn.esprit.korabook.reservation.dto.ReservationResponse;
import tn.esprit.korabook.reservation.entity.Reservation;
import tn.esprit.korabook.reservation.entity.StatutReservation;
import tn.esprit.korabook.reservation.exception.ConflictException;
import tn.esprit.korabook.reservation.exception.ResourceNotFoundException;
import tn.esprit.korabook.reservation.messaging.ReservationProducer;
import tn.esprit.korabook.reservation.repository.ReservationRepository;

@Service
@Transactional
public class ReservationService {

    /** Statuts qui bloquent un créneau. */
    static final Set<StatutReservation> ACTIFS =
            Set.of(StatutReservation.EN_ATTENTE_PAIEMENT, StatutReservation.CONFIRMEE);
    static final LocalTime OUVERTURE = LocalTime.of(8, 0);
    static final LocalTime FERMETURE = LocalTime.of(23, 0);
    static final BigDecimal TAUX_ACOMPTE = new BigDecimal("0.30");

    private final ReservationRepository reservationRepository;
    private final TarifProvider tarifProvider;
    private final ReservationProducer reservationProducer;

    public ReservationService(ReservationRepository reservationRepository,
                              TarifProvider tarifProvider,
                              ReservationProducer reservationProducer) {
        this.reservationRepository = reservationRepository;
        this.tarifProvider = tarifProvider;
        this.reservationProducer = reservationProducer;
    }

    public ReservationResponse create(ReservationRequest request) {
        LocalTime debut = request.heureDebut().withMinute(0).withSecond(0).withNano(0);
        if (debut.isBefore(OUVERTURE) || !debut.isBefore(FERMETURE)) {
            throw new IllegalArgumentException("Les créneaux vont de 08:00 à 22:00 (dernier créneau)");
        }
        if (reservationRepository.existsByTerrainIdAndDateReservationAndHeureDebutAndStatutIn(
                request.terrainId(), request.date(), debut, ACTIFS)) {
            throw new ConflictException("Ce créneau est déjà réservé pour ce terrain");
        }
        TarifInfo tarif = tarifProvider.getTarif(request.terrainId(), request.date(), debut);
        if (!tarif.reservable()) {
            throw new ConflictException("Ce terrain n'est pas réservable (maintenance ou fermé)");
        }
        Reservation r = Reservation.builder()
                .reference(genererReference(request.date()))
                .terrainId(request.terrainId())
                .terrainNom(tarif.terrainNom())
                .joueurId(request.joueurId())
                .dateReservation(request.date())
                .heureDebut(debut)
                .heureFin(debut.plusMinutes(tarif.dureeMinutes()))
                .montantTotal(tarif.prix())
                .montantAcompte(tarif.prix().multiply(TAUX_ACOMPTE).setScale(3, RoundingMode.HALF_UP))
                .statut(StatutReservation.EN_ATTENTE_PAIEMENT)
                .dateCreation(LocalDateTime.now())
                .build();
        Reservation saved = reservationRepository.save(r);

        // Publication asynchrone dans RabbitMQ (consommée par ms-paiement)
        String message = "Nouvelle réservation " + saved.getReference() + " : " + saved.getTerrainNom()
                + " le " + saved.getDateReservation() + " à " + saved.getHeureDebut()
                + ", acompte à payer : " + saved.getMontantAcompte() + " TND (joueur " + saved.getJoueurId() + ")";
        reservationProducer.envoyerNotification(message);
        return ReservationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        return ReservationMapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> list(String joueurId, StatutReservation statut) {
        List<Reservation> liste;
        if (joueurId != null) {
            liste = reservationRepository.findByJoueurId(joueurId);
        } else if (statut != null) {
            liste = reservationRepository.findByStatut(statut);
        } else {
            liste = reservationRepository.findAll();
        }
        return liste.stream()
                .filter(r -> statut == null || r.getStatut() == statut)
                .map(ReservationMapper::toResponse)
                .toList();
    }

    /** Créneaux d'une heure de 08:00 à 23:00 pour un terrain et une date. */
    @Transactional(readOnly = true)
    public List<CreneauResponse> creneaux(Long terrainId, LocalDate date) {
        Set<LocalTime> pris = new java.util.HashSet<>();
        reservationRepository.findByTerrainIdAndDateReservationAndStatutIn(terrainId, date, ACTIFS)
                .forEach(r -> pris.add(r.getHeureDebut()));
        List<CreneauResponse> creneaux = new ArrayList<>();
        for (LocalTime h = OUVERTURE; h.isBefore(FERMETURE); h = h.plusHours(1)) {
            BigDecimal prix = tarifProvider.getTarif(terrainId, date, h).prix();
            creneaux.add(new CreneauResponse(h, h.plusHours(1), !pris.contains(h), prix));
        }
        return creneaux;
    }

    /** Annulation possible jusqu'à 24h avant le créneau. */
    public ReservationResponse annuler(Long id, String motif) {
        Reservation r = find(id);
        if (!ACTIFS.contains(r.getStatut())) {
            throw new ConflictException("Impossible d'annuler une réservation au statut " + r.getStatut());
        }
        LocalDateTime debut = LocalDateTime.of(r.getDateReservation(), r.getHeureDebut());
        if (LocalDateTime.now().plusHours(24).isAfter(debut)) {
            throw new ConflictException("Annulation impossible moins de 24h avant le créneau");
        }
        r.setStatut(StatutReservation.ANNULEE);
        r.setMotifAnnulation(motif);
        return ReservationMapper.toResponse(r);
    }

    /** Confirmation après paiement de l'acompte. */
    public ReservationResponse confirmer(Long id) {
        Reservation r = find(id);
        if (r.getStatut() != StatutReservation.EN_ATTENTE_PAIEMENT) {
            throw new ConflictException("Seule une réservation EN_ATTENTE_PAIEMENT peut être confirmée");
        }
        r.setStatut(StatutReservation.CONFIRMEE);
        return ReservationMapper.toResponse(r);
    }

    public void delete(Long id) {
        reservationRepository.delete(find(id));
    }

    private Reservation find(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation " + id + " introuvable"));
    }

    private String genererReference(LocalDate date) {
        return "KB-" + date.format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                + String.format("%04X", ThreadLocalRandom.current().nextInt(0x10000));
    }
}
