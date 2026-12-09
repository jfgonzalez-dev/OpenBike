package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.ui.Model;
import dev.jfgonzalez.openbike.service.UsuarioService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller 
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("usuarios", usuarioService.getAll());
        return "usuario/list";
    }
    
}
