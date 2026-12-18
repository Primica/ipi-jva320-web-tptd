package com.ipi.jva320.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires du modèle métier (sans Spring / sans DB).
 */
class SalarieAideADomicileTest {

    @Test
    void aLegalementDroitADesCongesPayes_quandPlusDeDixJoursTravaillesNMoins1() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Alice",
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2023, 1, 1),
                0, 0,
                11, 10, 0);

        assertThat(salarie.aLegalementDroitADesCongesPayes()).isTrue();
    }

    @Test
    void aLegalementDroitADesCongesPayes_quandDixJoursOuMoins_estFaux() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Bob",
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2023, 1, 1),
                0, 0,
                10, 10, 0);

        assertThat(salarie.aLegalementDroitADesCongesPayes()).isFalse();
    }

    @Test
    void getCongesPayesRestantAnneeNMoins1_soustraitLesPris() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Carole",
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2023, 1, 1),
                0, 0,
                80, 10, 4);

        assertThat(salarie.getCongesPayesRestantAnneeNMoins1()).isEqualTo(6.0);
    }

    @Test
    void constructeur_renseigneLesChamps() {
        LocalDate debut = LocalDate.of(2021, 7, 1);
        LocalDate enCours = LocalDate.of(2024, 3, 1);

        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Jeannette Dupontelle", debut, enCours,
                0, 0, 10, 1, 0);

        assertThat(salarie.getNom()).isEqualTo("Jeannette Dupontelle");
        assertThat(salarie.getMoisDebutContrat()).isEqualTo(debut);
        assertThat(salarie.getMoisEnCours()).isEqualTo(enCours);
        assertThat(salarie.getJoursTravaillesAnneeNMoins1()).isEqualTo(10);
        assertThat(salarie.getCongesPayesAcquisAnneeNMoins1()).isEqualTo(1);
    }
}
