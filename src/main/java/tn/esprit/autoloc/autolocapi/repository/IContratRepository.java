package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Retourne les contrats valides dont la réservation se termine entre today et la date limite donnée.
     */
    @Query("SELECT c FROM Contrat c " +
           "JOIN c.reservation r " +
           "WHERE c.valide = true " +
           "AND r.dateFin >= :today " +
           "AND r.dateFin <= :dateLimite")
    List<Contrat> findContratsArrivantAEcheance(@Param("today") LocalDate today,
                                                @Param("dateLimite") LocalDate dateLimite);
}
