package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeSchedulerServiceTest {

    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private VehiculeSchedulerService schedulerService;

    private Vehicule vehicule;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        vehicule.setImmatriculation("TN-123-AB");
        vehicule.setModele("Clio");
        vehicule.setStatut(StatutVehicule.LOUE);

        reservation = new Reservation();
        reservation.setIdReservation(10L);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setDateFin(LocalDate.now().minusDays(1)); // terminée hier
        reservation.setVehicule(vehicule);
    }

    @Test
    @DisplayName("Doit passer la réservation à TERMINEE et le véhicule à DISPONIBLE")
    void cloturerLocationsTerminees_nominale() {
        when(reservationRepository.findByStatutAndDateFinLessThanEqual(
                eq(StatutReservation.CONFIRMEE), any(LocalDate.class)))
                .thenReturn(List.of(reservation));

        schedulerService.cloturerLocationsTerminees();

        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
    }

    @Test
    @DisplayName("Ne doit pas modifier le véhicule s'il est déjà en MAINTENANCE")
    void cloturerLocationsTerminees_vehiculeEnMaintenance() {
        vehicule.setStatut(StatutVehicule.MAINTENANCE);

        when(reservationRepository.findByStatutAndDateFinLessThanEqual(
                eq(StatutReservation.CONFIRMEE), any(LocalDate.class)))
                .thenReturn(List.of(reservation));

        schedulerService.cloturerLocationsTerminees();

        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE); // inchangé
    }

    @Test
    @DisplayName("Ne doit rien faire si aucune location terminée")
    void cloturerLocationsTerminees_aucuneLocation() {
        when(reservationRepository.findByStatutAndDateFinLessThanEqual(
                eq(StatutReservation.CONFIRMEE), any(LocalDate.class)))
                .thenReturn(List.of());

        schedulerService.cloturerLocationsTerminees();

        // Le repository ne doit pas être appelé une deuxième fois
        verify(reservationRepository, times(1))
                .findByStatutAndDateFinLessThanEqual(any(), any());
    }
}
