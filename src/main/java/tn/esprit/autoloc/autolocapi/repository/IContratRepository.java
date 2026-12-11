package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // -------------------------------------------------------------------------
    // Keyword query 1 — contrats d'un client par nom + prénom
    // -------------------------------------------------------------------------
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // -------------------------------------------------------------------------
    // Keyword query 3 — agences dont un contrat dépasse un montant donné
    // (exposé via IAgenceRepository mais la requête porte sur Contrat)
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // Scheduler (existant)
    // -------------------------------------------------------------------------
    @Query("SELECT c FROM Contrat c " +
           "JOIN c.reservation r " +
           "WHERE c.valide = true " +
           "AND r.dateFin >= :today " +
           "AND r.dateFin <= :dateLimite")
    List<Contrat> findContratsArrivantAEcheance(@Param("today") LocalDate today,
                                                @Param("dateLimite") LocalDate dateLimite);

    // -------------------------------------------------------------------------
    // JPQL query 3 — contrats arrivant à échéance sous N heures
    // -------------------------------------------------------------------------
    @Query("SELECT c FROM Contrat c " +
           "JOIN c.reservation r " +
           "WHERE c.valide = true " +
           "AND r.dateFin >= :now " +
           "AND r.dateFin <= :limite")
    List<Contrat> findContratsArrivantSousNHeures(@Param("now")    LocalDate now,
                                                  @Param("limite") LocalDate limite);
}

