package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.openbike.service.BusquedaService;

@Controller
@RequestMapping("/buscar")
public class BusquedaController {

    private final BusquedaService busquedaService;

    public BusquedaController(BusquedaService busquedaService) {
        this.busquedaService = busquedaService;
    }

    @GetMapping
    public String buscar(@RequestParam(name = "q", defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("resultado", busquedaService.buscar(q));
        return "busqueda/resultados";
    }
}