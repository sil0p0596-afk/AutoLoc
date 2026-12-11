package tn.esprit.autoloc.autolocapi.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Résultat de la requête JPQL "top 5 clients par nombre de réservations".
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientTopDTO {
    private Long   idClient;
    private String nom;
    private String prenom;
    private String email;
    private Long   nbReservations;
}
