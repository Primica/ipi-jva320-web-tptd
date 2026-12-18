package com.ipi.jva320.service;

import com.ipi.jva320.exception.SalarieException;
import com.ipi.jva320.model.SalarieAideADomicile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests d'intégration service + JPA + PostgreSQL.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SalarieAideADomicileServiceIntegrationTest {

    @Autowired
    private SalarieAideADomicileService service;

    @Test
    void creerPuisLireUnSalarie() throws Exception {
        SalarieAideADomicile created = service.creerSalarieAideADomicile(new SalarieAideADomicile(
                "Integration Test",
                LocalDate.of(2022, 12, 5),
                LocalDate.of(2022, 12, 5),
                20, 0, 80, 10, 1));

        assertThat(created.getId()).isNotNull();
        assertThat(service.countSalaries()).isEqualTo(1L);
        assertThat(service.getSalarie(created.getId()).getNom()).isEqualTo("Integration Test");
    }

    @Test
    void updateSalarie_modifieLeNom() throws Exception {
        SalarieAideADomicile created = service.creerSalarieAideADomicile(new SalarieAideADomicile(
                "Avant", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0));
        created.setNom("Après");

        SalarieAideADomicile updated = service.updateSalarieAideADomicile(created);

        assertThat(updated.getNom()).isEqualTo("Après");
        assertThat(service.getSalarie(created.getId()).getNom()).isEqualTo("Après");
    }

    @Test
    void deleteSalarie_supprimeEnBase() throws Exception {
        SalarieAideADomicile created = service.creerSalarieAideADomicile(new SalarieAideADomicile(
                "A supprimer", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0));

        service.deleteSalarieAideADomicile(created.getId());

        assertThat(service.getSalarie(created.getId())).isNull();
        assertThat(service.countSalaries()).isZero();
    }

    @Test
    void deleteSalarie_inexistant_leveException() {
        assertThatThrownBy(() -> service.deleteSalarieAideADomicile(123456L))
                .isInstanceOf(SalarieException.class);
    }
}
