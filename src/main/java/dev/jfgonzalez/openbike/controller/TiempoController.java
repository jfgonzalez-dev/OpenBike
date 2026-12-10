package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.openbike.service.TiempoService;

@Controller
@RequestMapping("/tiempo")
public class TiempoController {

    private final TiempoService tiempoService;

    public TiempoController(TiempoService tiempoService) {
        this.tiempoService = tiempoService;
    }

    // Ejemplo: http://localhost:8080/tiempo?ciudad=Oviedo
    @GetMapping
    public String getTiempo(@RequestParam(defaultValue = "Madrid") String ciudad, Model model) {
        try {
            model.addAttribute("tiempo", tiempoService.getTiempoPorNombre(ciudad).orElse(null));
        } catch (Exception e) {
            // si la API falla (sin internet, etc.) no queremos una pagina de error fea
            model.addAttribute("error", "No se ha podido consultar OpenWeather: " + e.getMessage());
        }
        model.addAttribute("ciudad", ciudad);
        return "tiempo/ver";
    }
}
