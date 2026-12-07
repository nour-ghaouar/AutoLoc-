package tn.esprit.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autolocapi.domain.Reservation;
import tn.esprit.autolocapi.domain.StatutReservation;
import tn.esprit.autolocapi.domain.StatutVehicule;
import tn.esprit.autolocapi.domain.Vehicule;

import tn.esprit.autolocapi.repository.IReservationRepository;
import tn.esprit.autolocapi.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    VehiculeSchedulerService.class
            );

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    // Tous les jours à 1h00 du matin
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void terminerLocations() {

        LocalDate aujourdHui =
                LocalDate.now();

        List<Reservation> reservations =
                reservationRepository
                        .findByDateFinLessThanEqualAndStatut(
                                aujourdHui,
                                StatutReservation.CONFIRMEE
                        );

        for (Reservation reservation : reservations) {

            // Fermer la réservation
            reservation.setStatut(
                    StatutReservation.TERMINEE
            );

            // Récupérer le véhicule
            Vehicule vehicule =
                    reservation.getVehicule();

            if (vehicule != null) {

                // Remettre le véhicule disponible
                vehicule.setStatut(
                        StatutVehicule.DISPONIBLE
                );

                vehiculeRepository.save(
                        vehicule
                );
            }

            reservationRepository.save(
                    reservation
            );

            logger.info(
                    "Réservation {} terminée automatiquement",
                    reservation.getIdReservation()
            );
        }

        logger.info(
                "{} location(s) terminée(s)",
                reservations.size()
        );
    }
}