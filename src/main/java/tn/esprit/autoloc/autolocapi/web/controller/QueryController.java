package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.service.IQueryService;
import tn.esprit.autoloc.autolocapi.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/queries")
@RequiredArgsConstructor
@Tag(name = "Requêtes métier", description = "Keyword queries et requêtes JPQL avancées")
public class QueryController {

    private final IQueryService queryService;

    // =========================================================================
    // KEYWORD QUERIES
    // =========================================================================

    @Operation(summary = "KW1 — Contrats d'un client par nom et prénom")
    @GetMapping("/contrats/client")
    public List<ContratDTO> contratsParClient(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return queryService.contratsParClient(nom, prenom);
    }

    @Operation(summary = "KW2 — Réservations d'un client pour un véhicule, dateFin entre deux dates, triées par dateFin DESC")
    @GetMapping("/reservations/client-vehicule")
    public List<ReservationDTO> reservationsClientVehicule(
            @RequestParam Long idClient,
            @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return queryService.reservationsClientVehicule(idClient, idVehicule, from, to);
    }

    @Operation(summary = "KW3 — Agences ayant au moins un contrat dont le montant dépasse le seuil")
    @GetMapping("/agences/contrat-superieur")
    public List<AgenceDTO> agencesAvecContratSuperieurA(
            @RequestParam BigDecimal montantMin) {
        return queryService.agencesAvecContratSuperieurA(montantMin);
    }

    // =========================================================================
    // JPQL QUERIES
    // =========================================================================

    @Operation(summary = "JPQL1 — Véhicules disponibles pour une ville, une catégorie et une période (sans réservation chevauchante)")
    @GetMapping("/vehicules/disponibles")
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return queryService.vehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "JPQL2 — Chiffre d'affaires (somme des montants de contrats) par agence")
    @GetMapping("/agences/chiffre-affaires")
    public List<AgenceChiffreAffairesDTO> chiffreAffairesParAgence() {
        return queryService.chiffreAffairesParAgence();
    }

    @Operation(summary = "JPQL3 — Contrats arrivant à échéance sous N heures")
    @GetMapping("/contrats/echeance")
    public List<ContratDTO> contratsArrivantSousNHeures(
            @RequestParam int nHeures) {
        return queryService.contratsArrivantSousNHeures(nHeures);
    }

    @Operation(summary = "JPQL4 — Top 5 clients par nombre de réservations")
    @GetMapping("/clients/top5")
    public List<ClientTopDTO> top5ClientsParNbReservations() {
        return queryService.top5ClientsParNbReservations();
    }
}
