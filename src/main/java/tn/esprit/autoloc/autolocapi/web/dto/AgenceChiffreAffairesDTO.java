package tn.esprit.autoloc.autolocapi.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Résultat de la requête JPQL "chiffre d'affaires par agence".
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgenceChiffreAffairesDTO {
    private Long    idAgence;
    private String  nomAgence;
    private String  ville;
    private BigDecimal chiffreAffaires;
}
