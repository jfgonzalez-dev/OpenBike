package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.openbike.service.CorredorService;
import org.springframework.web.bind.annotation.GetMapping;


@Controller 
@RequestMapping("/corredores")
public class CorredorController {
    
    private final CorredorService corredorService;

    public CorredorController(CorredorService corredorService) {
        this.corredorService = corredorService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("corredores", corredorService.getAll());
        return "corredor/list";
    }
    
}
