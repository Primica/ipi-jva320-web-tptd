package com.ipi.jva320.web;

import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class SalarieController {

    @Autowired
    private SalarieAideADomicileService salarieAideADomicileService;

    @GetMapping("/salaries/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        SalarieAideADomicile salarie = salarieAideADomicileService.getSalarie(id);
        if (salarie == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salarié introuvable : " + id);
        }
        model.addAttribute("salarie", salarie);
        model.addAttribute("nbSalaries", salarieAideADomicileService.countSalaries());
        return "detail_Salarie";
    }
}
