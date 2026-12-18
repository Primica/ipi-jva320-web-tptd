package com.ipi.jva320.service;

import com.ipi.jva320.exception.SalarieException;
import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.repository.SalarieAideADomicileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service (repository mocké).
 */
@ExtendWith(MockitoExtension.class)
class SalarieAideADomicileServiceTest {

    @Mock
    private SalarieAideADomicileRepository repository;

    @InjectMocks
    private SalarieAideADomicileService service;

    @Test
    void countSalaries_delegueAuRepository() {
        when(repository.count()).thenReturn(3L);

        assertThat(service.countSalaries()).isEqualTo(3L);
        verify(repository).count();
    }

    @Test
    void getSalarie_retourneNullSiAbsent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getSalarie(99L)).isNull();
    }

    @Test
    void getSalarie_retourneLeSalarieSiPresent() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Jean", LocalDate.of(2022, 12, 5), LocalDate.of(2022, 12, 5),
                20, 0, 80, 10, 1);
        salarie.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(salarie));

        assertThat(service.getSalarie(1L)).isSameAs(salarie);
    }

    @Test
    void getSalaries_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.getSalaries()).isEmpty();
    }

    @Test
    void creerSalarieAideADomicile_refuseUnIdFourni() {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "X", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0);
        salarie.setId(1L);

        assertThatThrownBy(() -> service.creerSalarieAideADomicile(salarie))
                .isInstanceOf(SalarieException.class)
                .hasMessageContaining("id");
    }

    @Test
    void creerSalarieAideADomicile_persisteSansId() throws Exception {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Nouveau", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0);
        when(repository.save(any())).thenAnswer(inv -> {
            SalarieAideADomicile s = inv.getArgument(0);
            s.setId(42L);
            return s;
        });

        SalarieAideADomicile saved = service.creerSalarieAideADomicile(salarie);

        assertThat(saved.getId()).isEqualTo(42L);
        verify(repository).save(salarie);
    }
}
