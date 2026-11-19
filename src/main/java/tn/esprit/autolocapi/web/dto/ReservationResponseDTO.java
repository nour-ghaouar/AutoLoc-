package tn.esprit.autolocapi.web.dto;

import tn.esprit.autolocapi.domain.StatutReservation;

import java.time.LocalDate;

public record ReservationResponseDTO(

        Long idReservation,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut,

        Long clientId,
        String clientNom,
        String clientPrenom,

        Long vehiculeId,
        Long contratId

) {
}