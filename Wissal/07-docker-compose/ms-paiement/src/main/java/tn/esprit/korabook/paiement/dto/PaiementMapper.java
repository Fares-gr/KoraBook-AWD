package tn.esprit.korabook.paiement.dto;

import tn.esprit.korabook.paiement.entity.Paiement;
import tn.esprit.korabook.paiement.entity.Remboursement;

public final class PaiementMapper {

    private PaiementMapper() {
    }

    public static PaiementResponse toResponse(Paiement p) {
        return new PaiementResponse(p.getId(), p.getReservationId(), p.getJoueurId(), p.getMontant(),
                p.getDevise(), p.getMethode().name(), p.getStatut().name(), p.getReferenceTransaction(),
                p.getDateCreation(), p.montantRembourse());
    }

    public static RemboursementResponse toResponse(Remboursement r) {
        return new RemboursementResponse(r.getId(), r.getPaiement().getId(), r.getMontant(), r.getMotif(),
                r.getDate());
    }
}
