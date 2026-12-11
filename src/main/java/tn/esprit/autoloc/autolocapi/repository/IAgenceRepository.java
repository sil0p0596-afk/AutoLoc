package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // -------------------------------------------------------------------------
    // Keyword query 3 — agences ayant au moins un contrat dont montantTotal > seuil
    // -------------------------------------------------------------------------
    @Query("SELECT DISTINCT a FROM Agence a " +
           "JOIN a.vehicules v " +
           "JOIN v.reservations r " +
           "JOIN r.contrat c " +
           "WHERE c.montantTotal > :montantMin")
    List<Agence> findAgencesAvecContratSuperieurA(@Param("montantMin") BigDecimal montantMin);

    // -------------------------------------------------------------------------
    // JPQL query 2 — chiffre d'affaires par agence
    // Retourne Object[] : [0]=Agence, [1]=BigDecimal (somme montants)
    // -------------------------------------------------------------------------
    @Query("SELECT a, SUM(c.montantTotal) FROM Agence a " +
           "JOIN a.vehicules v " +
           "JOIN v.reservations r " +
           "JOIN r.contrat c " +
           "GROUP BY a")
    List<Object[]> findChiffreAffairesParAgence();
}

