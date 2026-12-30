package tn.esprit.korabook.paiement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.korabook.paiement.dto.PaiementMapper;
import tn.esprit.korabook.paiement.dto.PaiementRequest;
import tn.esprit.korabook.paiement.dto.PaiementResponse;
import tn.esprit.korabook.paiement.dto.RemboursementRequest;
import tn.esprit.korabook.paiement.dto.RemboursementResponse;
import tn.esprit.korabook.paiement.dto.ResultatPaiement;
import tn.esprit.korabook.paiement.entity.Paiement;
import tn.esprit.korabook.paiement.entity.Remboursement;
import tn.esprit.korabook.paiement.entity.StatutPaiement;
import tn.esprit.korabook.paiement.exception.ConflictException;
import tn.esprit.korabook.paiement.exception.ResourceNotFoundException;
import tn.esprit.korabook.paiement.messaging.PaiementProducer;
import tn.esprit.korabook.paiement.repository.PaiementRepository;

@Service
@Transactional
public class PaiementService {

    /** Plafond du prestataire simulé : au-delà, le paiement est refusé (statut ECHOUE). */
    static final BigDecimal PLAFOND = new BigDecimal("500");

    private final PaiementRepository paiementRepository;
    private final PaiementProducer paiementProducer;

    public PaiementService(PaiementRepository paiementRepository, PaiementProducer paiementProducer) {
        this.paiementRepository = paiementRepository;
        this.paiementProducer = paiementProducer;
    }

    public ResultatPaiement payer(PaiementRequest request, String idempotencyKey) {
        String cle = (idempotencyKey == null || idempotencyKey.isBlank()) ? UUID.randomUUID().toString() : idempotencyKey;
        var existant = paiementRepository.findByCleIdempotence(cle);
        if (existant.isPresent()) {
            return new ResultatPaiement(PaiementMapper.toResponse(existant.get()), false);
        }
        if (paiementRepository.existsByReservationIdAndStatut(request.reservationId(), StatutPaiement.REUSSI)) {
            throw new ConflictException("L'acompte de la réservation " + request.reservationId() + " est déjà payé");
        }
        BigDecimal montant = request.montant();
        boolean accepte = montant.compareTo(PLAFOND) <= 0;
        Paiement p = Paiement.builder()
                .reservationId(request.reservationId())
                .joueurId(request.joueurId())
                .montant(montant)
                .devise("TND")
                .methode(request.methode())
                .statut(accepte ? StatutPaiement.REUSSI : StatutPaiement.ECHOUE)
                .referenceTransaction(accepte ? "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase() : null)
                .cleIdempotence(cle)
                .dateCreation(LocalDateTime.now())
                .build();
        Paiement saved = paiementRepository.save(p);

        if (saved.getStatut() == StatutPaiement.REUSSI) {
            // Publication asynchrone dans RabbitMQ (consommée par ms-joueur)
            paiementProducer.envoyerNotification("Paiement réussi : " + saved.getMontant() + " TND pour la réservation "
                    + saved.getReservationId() + " (joueur " + saved.getJoueurId() + "), transaction "
                    + saved.getReferenceTransaction());
        }
        return new ResultatPaiement(PaiementMapper.toResponse(saved), true);
    }

    @Transactional(readOnly = true)
    public PaiementResponse getById(Long id) {
        return PaiementMapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<PaiementResponse> list(Long reservationId, String joueurId) {
        List<Paiement> liste = reservationId != null ? paiementRepository.findByReservationId(reservationId)
                : joueurId != null ? paiementRepository.findByJoueurId(joueurId)
                : paiementRepository.findAll();
        return liste.stream().map(PaiementMapper::toResponse).toList();
    }

    /** Remboursement total ou partiel d'un paiement réussi. */
    public RemboursementResponse rembourser(Long id, RemboursementRequest request) {
        Paiement p = find(id);
        if (p.getStatut() != StatutPaiement.REUSSI && p.getStatut() != StatutPaiement.PARTIELLEMENT_REMBOURSE) {
            throw new ConflictException("Seul un paiement réussi peut être remboursé (statut actuel : " + p.getStatut() + ")");
        }
        BigDecimal restant = p.getMontant().subtract(p.montantRembourse());
        if (request.montant().compareTo(restant) > 0) {
            throw new ConflictException("Montant trop élevé : il reste " + restant + " TND remboursables");
        }
        Remboursement r = Remboursement.builder().montant(request.montant()).motif(request.motif())
                .date(LocalDateTime.now()).paiement(p).build();
        p.getRemboursements().add(r);
        p.setStatut(request.montant().compareTo(restant) == 0 ? StatutPaiement.REMBOURSE
                : StatutPaiement.PARTIELLEMENT_REMBOURSE);
        paiementRepository.saveAndFlush(p);
        return PaiementMapper.toResponse(r);
    }

    @Transactional(readOnly = true)
    public List<RemboursementResponse> remboursements(Long id) {
        return find(id).getRemboursements().stream().map(PaiementMapper::toResponse).toList();
    }

    private Paiement find(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement " + id + " introuvable"));
    }
}
