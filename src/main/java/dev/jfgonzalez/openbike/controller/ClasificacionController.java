package dev.jfgonzalez.openbike.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.openbike.service.ClasificacionService;
import dev.jfgonzalez.openbike.service.ClasificacionCsvService;
import dev.jfgonzalez.openbike.service.EtapaService;

@Controller
@RequestMapping("/clasificaciones")
public class ClasificacionController {

    private final ClasificacionService clasificacionService;
    private final ClasificacionCsvService clasificacionCsvService;
    private final EtapaService etapaService;

    public ClasificacionController(ClasificacionService clasificacionService,
            ClasificacionCsvService clasificacionCsvService,
            EtapaService etapaService) {
        this.clasificacionService = clasificacionService;
        this.clasificacionCsvService = clasificacionCsvService;
        this.etapaService = etapaService;
    }

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("clasificaciones", clasificacionService.getAll());
        model.addAttribute("etapas", etapaService.getAll());
        return "clasificacion/list";
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarCsv(
            @RequestParam(required = false) Long etapaId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + clasificacionCsvService.nombreArchivo(etapaId) + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(clasificacionCsvService.exportar(etapaId));
    }
}
