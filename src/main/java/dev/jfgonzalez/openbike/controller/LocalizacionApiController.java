package dev.jfgonzalez.openbike.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.jfgonzalez.openbike.dto.LocalizacionDto;
import dev.jfgonzalez.openbike.service.LocalizacionService;

@RestController
@RequestMapping("/api/etapas")
public class LocalizacionApiController {

    private final LocalizacionService localizacionService;

    public LocalizacionApiController(LocalizacionService localizacionService) {
        this.localizacionService = localizacionService;
    }

    @GetMapping("/{etapaId}/localizaciones")
    public List<LocalizacionDto> getByEtapa(@PathVariable Long etapaId) {
        return localizacionService.getByEtapa(etapaId);
    }
}