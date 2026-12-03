package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié qui clôture chaque nuit (01h00) les locations terminées :
 * <ul>
 *   <li>Passe la réservation à {@link StatutReservation#TERMINEE}</li>
 *   <li>Remet le véhicule associé à {@link StatutVehicule#DISPONIBLE}</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /**
     * Cron : 0 0 1 * * *  → tous les jours à 01:00:00.
     */
    @Transactional
    @Scheduled(cron = "0 0 1 * * *")
    public void cloturerLocationsTerminees() {
        LocalDate today = LocalDate.now();

        // Réservations CONFIRMEES dont la date de fin est passée (≤ hier)
        List<Reservation> reservationsTerminees = reservationRepository
                .findByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, today.minusDays(1));

        if (reservationsTerminees.isEmpty()) {
            log.info("[Scheduler – Clôture] Aucune location à clôturer ce jour ({}).", today);
            return;
        }

        log.info("[Scheduler – Clôture] {} location(s) à clôturer pour le {} :",
                reservationsTerminees.size(), today);

        for (Reservation r : reservationsTerminees) {
            // 1. Fermer la réservation
            r.setStatut(StatutReservation.TERMINEE);

            // 2. Remettre le véhicule disponible (uniquement s'il était en statut LOUE)
            if (r.getVehicule() != null
                    && StatutVehicule.LOUE.equals(r.getVehicule().getStatut())) {
                r.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
                log.info("  → Réservation #{} clôturée | Véhicule {} ({}) remis à DISPONIBLE",
                        r.getIdReservation(),
                        r.getVehicule().getImmatriculation(),
                        r.getVehicule().getModele());
            } else {
                log.info("  → Réservation #{} clôturée (véhicule déjà dans un autre statut).",
                        r.getIdReservation());
            }
        }

        // Les entités étant managed dans le contexte @Transactional,
        // les modifications sont persistées automatiquement au flush.
        log.info("[Scheduler – Clôture] Clôture terminée : {} réservation(s) passées à TERMINEE.",
                reservationsTerminees.size());
    }
}
