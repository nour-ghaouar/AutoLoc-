package tn.esprit.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autolocapi.domain.Contrat;
import tn.esprit.autolocapi.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    ContratSchedulerService.class
            );

    private final IContratRepository contratRepository;

    // Du lundi au vendredi à 7h00
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void verifierContratsArrivantAEcheance() {

        LocalDate aujourdHui =
                LocalDate.now();

        LocalDate dans48Heures =
                aujourdHui.plusDays(2);

        List<Contrat> contrats =
                contratRepository
                        .findByValideTrueAndReservation_DateFinBetween(
                                aujourdHui,
                                dans48Heures
                        );

        logger.info(
                "{} contrat(s) arrivent à échéance sous 48 heures",
                contrats.size()
        );

        for (Contrat contrat : contrats) {

            logger.info(
                    "Contrat {} - date d'échéance : {}",
                    contrat.getIdContrat(),
                    contrat.getReservation().getDateFin()
            );
        }
    }
}