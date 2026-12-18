package com.ipi.jva320.repository;

import com.ipi.jva320.model.SalarieAideADomicile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

/**
 * Tests d'intégration du repository JPA (vraie base PostgreSQL de test).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
class SalarieAideADomicileRepositoryIntegrationTest {

    @Autowired
    private SalarieAideADomicileRepository repository;

    @Test
    void save_et_findById() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Jeanne Dupond",
                LocalDate.of(2022, 1, 1),
                LocalDate.of(2023, 6, 1),
                10, 2.5, 80, 10, 2);

        SalarieAideADomicile saved = repository.save(salarie);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent()
                .get()
                .extracting(SalarieAideADomicile::getNom)
                .isEqualTo("Jeanne Dupond");
    }

    @Test
    void findByNom_retourneLeSalarie() {
        repository.save(new SalarieAideADomicile(
                "Robert Martin",
                LocalDate.of(2021, 1, 1),
                LocalDate.of(2023, 1, 1),
                0, 0, 50, 5, 0));

        assertThat(repository.findByNom("Robert Martin")).isNotNull();
        assertThat(repository.findByNom("Inconnu")).isNull();
    }

    @Test
    void count_refleteLesInsertions() {
        assertThat(repository.count()).isZero();

        repository.save(new SalarieAideADomicile(
                "A", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0));
        repository.save(new SalarieAideADomicile(
                "B", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0));

        assertThat(repository.count()).isEqualTo(2);
    }
}
