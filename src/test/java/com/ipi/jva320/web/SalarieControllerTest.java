package com.ipi.jva320.web;

import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(SalarieController.class)
class SalarieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SalarieAideADomicileService salarieAideADomicileService;

    @Test
    void list_afficheLesSalaries() throws Exception {
        when(salarieAideADomicileService.getSalaries()).thenReturn(List.of());
        when(salarieAideADomicileService.countSalaries()).thenReturn(0L);

        mockMvc.perform(get("/salaries"))
                .andExpect(status().isOk())
                .andExpect(view().name("list"))
                .andExpect(model().attributeExists("salaries"));
    }

    @Test
    void createForm_afficheUnSalarieVide() throws Exception {
        when(salarieAideADomicileService.countSalaries()).thenReturn(0L);

        mockMvc.perform(get("/salaries/aide/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail_Salarie"))
                .andExpect(model().attribute("salarie", hasProperty("id", nullValue())));
    }

    @Test
    void save_creeEtRedirigeVersLeDetail() throws Exception {
        SalarieAideADomicile created = new SalarieAideADomicile(
                "Nouveau", LocalDate.now(), LocalDate.now(), 0, 0, 0, 0, 0);
        created.setId(7L);
        when(salarieAideADomicileService.creerSalarieAideADomicile(any())).thenReturn(created);

        mockMvc.perform(post("/salaries/save")
                        .param("nom", "Nouveau")
                        .param("moisEnCours", "2024-01-01")
                        .param("moisDebutContrat", "2024-01-01")
                        .param("joursTravaillesAnneeN", "0")
                        .param("congesPayesAcquisAnneeN", "0")
                        .param("joursTravaillesAnneeNMoins1", "0")
                        .param("congesPayesAcquisAnneeNMoins1", "0")
                        .param("congesPayesPrisAnneeNMoins1", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salaries/7"));
    }

    @Test
    void detail_utiliseLeSalarieEnBase() throws Exception {
        SalarieAideADomicile salarie = new SalarieAideADomicile(
                "Jean", LocalDate.of(2022, 12, 5), LocalDate.of(2022, 12, 5),
                20, 0, 80, 10, 1);
        salarie.setId(1L);
        when(salarieAideADomicileService.getSalarie(1L)).thenReturn(salarie);
        when(salarieAideADomicileService.countSalaries()).thenReturn(1L);

        mockMvc.perform(get("/salaries/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail_Salarie"))
                .andExpect(model().attribute("salarie", hasProperty("nom", is("Jean"))));
    }

    @Test
    void detail_inexistant_retourne404() throws Exception {
        when(salarieAideADomicileService.getSalarie(1000L)).thenReturn(null);

        mockMvc.perform(get("/salaries/1000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_modifieEtRedirige() throws Exception {
        when(salarieAideADomicileService.updateSalarieAideADomicile(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/salaries/1")
                        .param("nom", "Jean Modifié")
                        .param("moisEnCours", "2022-12-05")
                        .param("moisDebutContrat", "2022-12-05")
                        .param("joursTravaillesAnneeN", "20")
                        .param("congesPayesAcquisAnneeN", "0")
                        .param("joursTravaillesAnneeNMoins1", "80")
                        .param("congesPayesAcquisAnneeNMoins1", "10")
                        .param("congesPayesPrisAnneeNMoins1", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salaries/1"));

        verify(salarieAideADomicileService).updateSalarieAideADomicile(any());
    }
}
