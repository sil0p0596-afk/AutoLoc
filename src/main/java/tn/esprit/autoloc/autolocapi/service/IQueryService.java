package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Regroupe toutes les requêtes métier avancées (keyword + JPQL).
 */
public interface IQueryService {

    // --- Keyword queries ---

    /** KW1 — Contrats d'un client par nom + prénom */
    List<ContratDTO> contratsParClient(String nom, String prenom);

    /** KW2 — Réservations d'un client pour un véhicule donné, dateFin dans [from,to], triées DESC */
    List<ReservationDTO> reservationsClientVehicule(Long idClient, Long idVehicule,
                                                    LocalDate from, LocalDate to);

    /** KW3 — Agences ayant un contrat dont le montant dépasse le seuil */
    List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montantMin);

    // --- JPQL queries ---

    /** JPQL1 — Véhicules disponibles pour ville + catégorie + période (sans chevauchement) */
    List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                           LocalDate dateDebut, LocalDate dateFin);

    /** JPQL2 — Chiffre d'affaires par agence */
    List<AgenceChiffreAffairesDTO> chiffreAffairesParAgence();

    /** JPQL3 — Contrats arrivant à échéance sous N heures */
    List<ContratDTO> contratsArrivantSousNHeures(int nHeures);

    /** JPQL4 — Top 5 clients par nombre de réservations */
    List<ClientTopDTO> top5ClientsParNbReservations();
}
