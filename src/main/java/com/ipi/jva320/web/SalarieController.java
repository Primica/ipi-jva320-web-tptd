package com.ipi.jva320.web;

import com.ipi.jva320.exception.SalarieException;
import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
public class SalarieController {

    @Autowired
    private SalarieAideADomicileService salarieAideADomicileService;

    @GetMapping("/salaries")
    public String list(Model model) {
        model.addAttribute("salaries", salarieAideADomicileService.getSalaries());
        model.addAttribute("nbSalaries", salarieAideADomicileService.countSalaries());
        return "list";
    }

    @GetMapping("/salaries/aide/new")
    public String createForm(Model model) {
        SalarieAideADomicile salarie = new SalarieAideADomicile();
        salarie.setMoisDebutContrat(LocalDate.now().withDayOfMonth(1));
        salarie.setMoisEnCours(LocalDate.now().withDayOfMonth(1));
        model.addAttribute("salarie", salarie);
        model.addAttribute("nbSalaries", salarieAideADomicileService.countSalaries());
        return "detail_Salarie";
    }

    @PostMapping("/salaries/save")
    public String save(@ModelAttribute SalarieAideADomicile salarie) throws SalarieException {
        SalarieAideADomicile created = salarieAideADomicileService.creerSalarieAideADomicile(salarie);
        return "redirect:/salaries/" + created.getId();
    }

    @GetMapping("/salaries/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        SalarieAideADomicile salarie = salarieAideADomicileService.getSalarie(id);
        if (salarie == null) {
            // id inexistant (ex. /salaries/1000) → 404, comportement HTTP normal
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salarié introuvable : " + id);
        }
        model.addAttribute("salarie", salarie);
        model.addAttribute("nbSalaries", salarieAideADomicileService.countSalaries());
        return "detail_Salarie";
    }

    @PostMapping("/salaries/{id}")
    public String update(@PathVariable("id") Long id, @ModelAttribute SalarieAideADomicile salarie)
            throws SalarieException {
        salarie.setId(id);
        salarieAideADomicileService.updateSalarieAideADomicile(salarie);
        return "redirect:/salaries/" + id;
    }
}
