package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.LocalizacionService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller 
@RequestMapping("/localizaciones")
public class LocalizacionController {

    private final LocalizacionService localizacionService;

    public LocalizacionController(LocalizacionService localizacionService) {
        this.localizacionService = localizacionService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("localizaciones", localizacionService.getAll());
        return "localizacion/list";
    }
    
}
