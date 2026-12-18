package com.ipi.jva320.e2e;

import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApplicationE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SalarieAideADomicileService salarieAideADomicileService;

    private SalarieAideADomicile salarie;

    @BeforeEach
    void setUp() throws Exception {
        salarie = salarieAideADomicileService.creerSalarieAideADomicile(new SalarieAideADomicile(
                "Jean",
                LocalDate.parse("2022-12-05"),
                LocalDate.parse("2022-12-05"),
                20, 0, 80, 10, 1));
    }

    @Test
    void pageAccueil_afficheMessageEtNombreDeSalaries() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bienvenue dans l&#39;interface d&#39;administration RH !")))
                .andExpect(content().string(containsString(">1</span> salariés")));
    }

    @Test
    void liste_afficheLesSalariesEtMasqueLesExemplesStatiques() throws Exception {
        mockMvc.perform(get("/salaries"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Jean")))
                .andExpect(content().string(not(containsString("Robert Martin"))));
    }

    @Test
    void detailSalarie_afficheLesDonneesEnBase() throws Exception {
        mockMvc.perform(get("/salaries/" + salarie.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Jean\"")))
                .andExpect(content().string(containsString("value=\"2022-12-05\"")));
    }

    @Test
    void detailSalarie_inexistant_retourne404() throws Exception {
        mockMvc.perform(get("/salaries/1000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creation_puisDetail() throws Exception {
        mockMvc.perform(post("/salaries/save")
                        .param("nom", "Nouveau Salarie")
                        .param("moisEnCours", "2024-06-01")
                        .param("moisDebutContrat", "2024-01-01")
                        .param("joursTravaillesAnneeN", "5")
                        .param("congesPayesAcquisAnneeN", "2.5")
                        .param("joursTravaillesAnneeNMoins1", "0")
                        .param("congesPayesAcquisAnneeNMoins1", "0")
                        .param("congesPayesPrisAnneeNMoins1", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/salaries/*"));
    }

    @Test
    void modification_persisteLeNom() throws Exception {
        mockMvc.perform(post("/salaries/" + salarie.getId())
                        .param("nom", "Jean Modifie")
                        .param("moisEnCours", "2022-12-05")
                        .param("moisDebutContrat", "2022-12-05")
                        .param("joursTravaillesAnneeN", "20")
                        .param("congesPayesAcquisAnneeN", "0")
                        .param("joursTravaillesAnneeNMoins1", "80")
                        .param("congesPayesAcquisAnneeNMoins1", "10")
                        .param("congesPayesPrisAnneeNMoins1", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/salaries/" + salarie.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Jean Modifie\"")));
    }
}
