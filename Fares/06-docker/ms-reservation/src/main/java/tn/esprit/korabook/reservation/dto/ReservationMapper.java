package tn.esprit.korabook.reservation.dto;

import tn.esprit.korabook.reservation.entity.Reservation;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(r.getId(), r.getReference(), r.getTerrainId(), r.getTerrainNom(),
                r.getJoueurId(), r.getDateReservation(), r.getHeureDebut(), r.getHeureFin(),
                r.getMontantTotal(), r.getMontantAcompte(), r.getStatut().name(), r.getDateCreation(),
                r.getMotifAnnulation());
    }
}
