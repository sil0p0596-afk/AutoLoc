package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // Scheduler (existant)
    List<Reservation> findByDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            LocalDate dateFin, LocalDate dateDebut);

    // Scheduler (existant)
    List<Reservation> findByStatutAndDateFinLessThanEqual(StatutReservation statut, LocalDate dateFin);

    // -------------------------------------------------------------------------
    // Keyword query 2 — réservations d'un client pour un véhicule,
    // dateFin dans un intervalle, triées par dateFin décroissant
    // -------------------------------------------------------------------------
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateFinDebut, LocalDate dateFinFin);
}

