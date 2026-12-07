package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autolocapi.domain.Reservation;
import tn.esprit.autolocapi.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    Optional<Reservation>
    findByDateDebutAndDateFin(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<Reservation>
    findByDateFinLessThanEqualAndStatut(
            LocalDate dateFin,
            StatutReservation statut
    );
}