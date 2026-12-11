package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autolocapi.domain.*;
import tn.esprit.autoloc.autolocapi.repository.*;
import tn.esprit.autoloc.autolocapi.web.dto.*;
import tn.esprit.autoloc.autolocapi.web.mapper.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QueryServiceImpl implements IQueryService {

    private final IContratRepository    contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository     agenceRepository;
    private final IVehiculeRepository   vehiculeRepository;
    private final IClientRepository     clientRepository;

    private final ContratMapper     contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper      agenceMapper;
    private final VehiculeMapper    vehiculeMapper;

    // -------------------------------------------------------------------------
    // KW1 — Contrats d'un client par nom + prénom
    // -------------------------------------------------------------------------
    @Override
    public List<ContratDTO> contratsParClient(String nom, String prenom) {
        return contratRepository
                .findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream()
                .map(contratMapper::toDTO)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // KW2 — Réservations d'un client pour un véhicule, dateFin dans [from,to]
    // -------------------------------------------------------------------------
    @Override
    public List<ReservationDTO> reservationsClientVehicule(Long idClient, Long idVehicule,
                                                           LocalDate from, LocalDate to) {
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, from, to)
                .stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // KW3 — Agences ayant un contrat dont montantTotal > seuil
    // -------------------------------------------------------------------------
    @Override
    public List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montantMin) {
        return agenceRepository
                .findAgencesAvecContratSuperieurA(montantMin)
                .stream()
                .map(agenceMapper::toDTO)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL1 — Véhicules disponibles pour ville + catégorie + période
    // -------------------------------------------------------------------------
    @Override
    public List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                  LocalDate dateDebut, LocalDate dateFin) {
        return vehiculeRepository
                .findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)
                .stream()
                .map(vehiculeMapper::toDTO)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL2 — Chiffre d'affaires par agence
    // -------------------------------------------------------------------------
    @Override
    public List<AgenceChiffreAffairesDTO> chiffreAffairesParAgence() {
        return agenceRepository.findChiffreAffairesParAgence()
                .stream()
                .map(row -> {
                    Agence a = (Agence) row[0];
                    BigDecimal ca = (BigDecimal) row[1];
                    return new AgenceChiffreAffairesDTO(
                            a.getIdAgence(), a.getNom(), a.getVille(), ca);
                })
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL3 — Contrats arrivant à échéance sous N heures
    // -------------------------------------------------------------------------
    @Override
    public List<ContratDTO> contratsArrivantSousNHeures(int nHeures) {
        LocalDate now    = LocalDate.now();
        // Ceiling: even 1 h ahead still means today + 1 day if it crosses midnight
        LocalDate limite = now.plusDays((long) Math.ceil(nHeures / 24.0));
        return contratRepository
                .findContratsArrivantSousNHeures(now, limite)
                .stream()
                .map(contratMapper::toDTO)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL4 — Top 5 clients par nombre de réservations
    // -------------------------------------------------------------------------
    @Override
    public List<ClientTopDTO> top5ClientsParNbReservations() {
        return clientRepository.findTop5ClientsParNbReservations()
                .stream()
                .map(row -> {
                    Client c  = (Client) row[0];
                    Long   nb = (Long)   row[1];
                    return new ClientTopDTO(
                            c.getIdClient(), c.getNom(), c.getPrenom(), c.getEmail(), nb);
                })
                .collect(Collectors.toList());
    }
}
