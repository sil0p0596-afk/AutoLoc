package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié qui détecte chaque matin (lundi–vendredi, 7h00) les contrats
 * dont la réservation arrive à échéance dans les 48 heures.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratEcheanceScheduler {

    private final IContratRepository contratRepository;

    /**
     * Cron : 0 0 7 * * MON-FRI  → tous les jours de semaine à 07:00:00.
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void alerterContratsProchesEcheance() {
        LocalDate today = LocalDate.now();
        LocalDate dateLimite = today.plusDays(2); // J+48 h

        List<Contrat> contrats = contratRepository
                .findContratsArrivantAEcheance(today, dateLimite);

        if (contrats.isEmpty()) {
            log.info("[Scheduler – Échéances] Aucun contrat n'arrive à échéance dans les 48 heures.");
            return;
        }

        log.warn("[Scheduler – Échéances] {} contrat(s) arrivent à échéance avant le {} :",
                contrats.size(), dateLimite);

        for (Contrat c : contrats) {
            log.warn("  → Contrat #{} | Réservation #{} | Fin : {} | Montant : {} TND",
                    c.getIdContrat(),
                    c.getReservation().getIdReservation(),
                    c.getReservation().getDateFin(),
                    c.getMontantTotal());
        }
    }
}
