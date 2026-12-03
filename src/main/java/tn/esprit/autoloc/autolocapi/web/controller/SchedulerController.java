package tn.esprit.autoloc.autolocapi.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.autolocapi.service.ContratEcheanceScheduler;
import tn.esprit.autoloc.autolocapi.service.VehiculeSchedulerService;

/**
 * Endpoints de déclenchement manuel des tâches planifiées.
 * À utiliser uniquement en développement / test — à sécuriser ou retirer en production.
 */
@RestController
@RequestMapping("/api/scheduler")
@RequiredArgsConstructor
public class SchedulerController {

    private final VehiculeSchedulerService vehiculeSchedulerService;
    private final ContratEcheanceScheduler contratEcheanceScheduler;

    /**
     * POST /api/scheduler/cloturer-locations
     * Déclenche manuellement la clôture des locations terminées
     * (statut véhicule → DISPONIBLE, réservation → TERMINEE).
     */
    @PostMapping("/cloturer-locations")
    public ResponseEntity<String> cloturerLocations() {
        vehiculeSchedulerService.cloturerLocationsTerminees();
        return ResponseEntity.ok("Clôture des locations terminées exécutée avec succès.");
    }

    /**
     * POST /api/scheduler/alertes-echeances
     * Déclenche manuellement la détection des contrats arrivant à échéance sous 48 h.
     */
    @PostMapping("/alertes-echeances")
    public ResponseEntity<String> alertesEcheances() {
        contratEcheanceScheduler.alerterContratsProchesEcheance();
        return ResponseEntity.ok("Détection des contrats proches de l'échéance exécutée avec succès.");
    }
}
