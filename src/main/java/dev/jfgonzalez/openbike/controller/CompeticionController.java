package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.openbike.service.CompeticionService;

import org.springframework.web.bind.annotation.GetMapping;


@Controller 
@RequestMapping("/competiciones")
public class CompeticionController {

    private final CompeticionService competicionService;

    public CompeticionController(CompeticionService competicionService) {
        this.competicionService = competicionService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("competiciones", competicionService.getAll());
        return "competicion/list";
    }
    
}
