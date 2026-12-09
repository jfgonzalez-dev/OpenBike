package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.EquipoService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller 
@RequestMapping("/equipos")
public class EquipoController {

    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("equipos", equipoService.getAll());
        return "equipo/list";
    }
    
}