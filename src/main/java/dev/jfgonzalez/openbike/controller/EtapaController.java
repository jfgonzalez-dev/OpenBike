package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.EtapaService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller 
@RequestMapping("/etapas")
public class EtapaController {

    private final EtapaService etapaService;

    public EtapaController(EtapaService etapaService) {
        this.etapaService = etapaService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("etapas", etapaService.getAll());
        return "etapa/list";
    }

    @GetMapping("/{id}")
    public String verMapa(@PathVariable Long id, Model model) {
        model.addAttribute("etapaId", id);
        return "etapa/mapa";
    }
    
}