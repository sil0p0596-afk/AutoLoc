package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // -------------------------------------------------------------------------
    // JPQL query 1 — véhicules disponibles pour ville + catégorie + période
    // Exclut les véhicules ayant une réservation chevauchant [dateDebut, dateFin]
    // -------------------------------------------------------------------------
    @Query("SELECT v FROM Vehicule v " +
           "JOIN v.agence a " +
           "WHERE a.ville = :ville " +
           "AND v.categorie = :categorie " +
           "AND v.statut = tn.esprit.autoloc.autolocapi.domain.StatutVehicule.DISPONIBLE " +
           "AND v.idVehicule NOT IN (" +
           "  SELECT r.vehicule.idVehicule FROM Reservation r " +
           "  WHERE r.dateDebut <= :dateFin " +
           "  AND r.dateFin >= :dateDebut" +
           ")")
    List<Vehicule> findVehiculesDisponibles(@Param("ville")      String ville,
                                            @Param("categorie")  CategorieVehicule categorie,
                                            @Param("dateDebut")  LocalDate dateDebut,
                                            @Param("dateFin")    LocalDate dateFin);
}

