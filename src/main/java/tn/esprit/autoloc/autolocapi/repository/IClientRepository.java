package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.autolocapi.domain.Client;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByNomAndPrenom(String nom, String prenom);

    // -------------------------------------------------------------------------
    // JPQL query 4 — top 5 clients par nombre de réservations
    // Retourne Object[] : [0]=Client, [1]=Long (nb réservations)
    // -------------------------------------------------------------------------
    @Query("SELECT c, COUNT(r) AS nbRes FROM Client c " +
           "JOIN c.reservations r " +
           "GROUP BY c " +
           "ORDER BY nbRes DESC " +
           "LIMIT 5")
    List<Object[]> findTop5ClientsParNbReservations();
}

