package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.ClasificacionService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller 
@RequestMapping("/clasificaciones")
public class ClasificacionController {

    private final ClasificacionService clasificacionService;

    public ClasificacionController(ClasificacionService clasificacionService) {
        this.clasificacionService = clasificacionService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("clasificaciones", clasificacionService.getAll());
        return "clasificacion/list";
    }
    
}
