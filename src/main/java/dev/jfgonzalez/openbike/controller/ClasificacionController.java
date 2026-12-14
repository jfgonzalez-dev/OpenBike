package dev.jfgonzalez.openbike.controller;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.service.ClasificacionService;
import dev.jfgonzalez.openbike.service.EtapaService;

@Controller
@RequestMapping("/clasificaciones")
public class ClasificacionController {

    private final ClasificacionService clasificacionService;
    private final EtapaService etapaService;

    public ClasificacionController(ClasificacionService clasificacionService,
            EtapaService etapaService) {
        this.clasificacionService = clasificacionService;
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

        List<Clasificacion> clasificaciones = clasificacionService.getAll().stream()
                .filter(c -> etapaId == null || (c.getEtapa() != null
                        && c.getEtapa().getId().equals(etapaId)))
                .sorted(Comparator
                        .comparing((Clasificacion c) -> c.getEtapa() == null
                                ? Long.MAX_VALUE
                                : c.getEtapa().getId())
                        .thenComparing(c -> c.getPosicion() == null
                                ? Long.MAX_VALUE
                                : c.getPosicion()))
                .toList();

        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append("ID;Etapa;ID etapa;Corredor;ID corredor;Equipo;Posicion\n");

        for (Clasificacion c : clasificaciones) {
            csv.append(escapar(c.getId())).append(';')
                    .append(escapar(c.getEtapa() == null ? "" : c.getEtapa().getNombre())).append(';')
                    .append(escapar(c.getEtapa() == null ? null : c.getEtapa().getId())).append(';')
                    .append(escapar(c.getCorredor() == null ? "" : c.getCorredor().getNombre())).append(';')
                    .append(escapar(c.getCorredor() == null ? null : c.getCorredor().getId())).append(';')
                    .append(escapar(c.getCorredor() == null || c.getCorredor().getEquipo() == null
                            ? ""
                            : c.getCorredor().getEquipo().getNombre())).append(';')
                    .append(escapar(c.getPosicion())).append('\n');
        }

        String nombre = etapaId == null
                ? "clasificacion_global.csv"
                : "clasificacion_etapa_" + etapaId + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + nombre + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String escapar(Object valor) {
        if (valor == null) {
            return "";
        }

        String texto = String.valueOf(valor).replace("\"", "\"\"");
        if (texto.contains(";") || texto.contains("\n") || texto.contains("\r")
                || texto.contains("\"")) {
            return "\"" + texto + "\"";
        }
        return texto;
    }
}
