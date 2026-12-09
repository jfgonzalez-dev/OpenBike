package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.SeguimientoService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller 
@RequestMapping("/seguimientos")
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    public SeguimientoController(SeguimientoService seguimientoService) {
        this.seguimientoService = seguimientoService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("seguimientos", seguimientoService.getAll());
        return "seguimiento/list";
    }
    
}
