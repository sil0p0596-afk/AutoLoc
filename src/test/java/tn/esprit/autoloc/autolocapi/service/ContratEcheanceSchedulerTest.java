package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratEcheanceSchedulerTest {

    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private ContratEcheanceScheduler schedulerService;

    private Contrat contrat;

    @BeforeEach
    void setUp() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(5L);
        reservation.setDateFin(LocalDate.now().plusDays(1)); // expire demain → dans les 48 h

        contrat = new Contrat();
        contrat.setIdContrat(1L);
        contrat.setMontantTotal(new BigDecimal("450.00"));
        contrat.setValide(true);
        contrat.setReservation(reservation);
    }

    @Test
    @DisplayName("Doit détecter un contrat arrivant à échéance dans 48 h")
    void alerterContratsProchesEcheance_avecContrats() {
        when(contratRepository.findContratsArrivantAEcheance(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(contrat));

        // Appel direct de la méthode (sans attendre le cron)
        schedulerService.alerterContratsProchesEcheance();

        verify(contratRepository, times(1))
                .findContratsArrivantAEcheance(any(), any());
    }

    @Test
    @DisplayName("Ne doit pas planter si aucun contrat proche")
    void alerterContratsProchesEcheance_sansContrats() {
        when(contratRepository.findContratsArrivantAEcheance(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());

        schedulerService.alerterContratsProchesEcheance();

        verify(contratRepository, times(1))
                .findContratsArrivantAEcheance(any(), any());
    }

    @Test
    @DisplayName("La date limite passée au repository doit être aujourd'hui + 2 jours")
    void alerterContratsProchesEcheance_dateCorrecte() {
        LocalDate expectedToday = LocalDate.now();
        LocalDate expectedLimite = expectedToday.plusDays(2);

        when(contratRepository.findContratsArrivantAEcheance(any(), any()))
                .thenReturn(List.of());

        schedulerService.alerterContratsProchesEcheance();

        verify(contratRepository).findContratsArrivantAEcheance(expectedToday, expectedLimite);
    }
}
