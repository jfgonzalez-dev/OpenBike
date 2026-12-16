package dev.jfgonzalez.openbike.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.openbike.dto.FiltroBusqueda;
import dev.jfgonzalez.openbike.service.BusquedaService;

@Controller
@RequestMapping("/buscar")
public class BusquedaController {

    private static final List<String> TIPOS = List.of("TODOS", "COMPETICION", "ETAPA", "LOCALIZACION", "EQUIPO", "CORREDOR");
    private static final List<String> ORDENES = List.of("az", "za", "posicion", "fecha", "fechaDesc");

    private final BusquedaService busquedaService;

    public BusquedaController(BusquedaService busquedaService) {
        this.busquedaService = busquedaService;
    }

    // Ejemplo: http://localhost:8080/buscar?tipo=ETAPA&fechaDesde=2026-07-01&fechaHasta=2026-07-31&orden=fecha
    @GetMapping
    public String buscar(
            @RequestParam(defaultValue = "") String texto,
            @RequestParam(defaultValue = "TODOS") String tipo,
            @RequestParam(required = false) Long competicionId,
            @RequestParam(required = false) Long equipoId,
            @RequestParam(required = false) Long etapaId,
            @RequestParam(required = false) Long maxPosicion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(defaultValue = "az") String orden,
            Model model) {

        // Si alguien escribe a mano un valor raro en la URL, usamos el de por defecto
        if (!TIPOS.contains(tipo)) {
            tipo = "TODOS";
        }
        if (!ORDENES.contains(orden)) {
            orden = "az";
        }
        // una posicion menor que 1 no tiene sentido
        if (maxPosicion != null && maxPosicion < 1) {
            maxPosicion = null;
        }

        // Lo que ha escrito el usuario, para volver a rellenar el formulario
        model.addAttribute("texto", texto);
        model.addAttribute("tipo", tipo);
        model.addAttribute("competicionId", competicionId);
        model.addAttribute("equipoId", equipoId);
        model.addAttribute("etapaId", etapaId);
        model.addAttribute("maxPosicion", maxPosicion);
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("orden", orden);

        // Contenido de los desplegables
        model.addAttribute("competiciones", busquedaService.getOpcionesCompeticiones());
        model.addAttribute("etapas", busquedaService.getOpcionesEtapas());
        model.addAttribute("equipos", busquedaService.getOpcionesEquipos());

        // Rango de fechas al reves: avisamos en vez de devolver una lista vacia sin explicacion
        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            model.addAttribute("error", "La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
            model.addAttribute("resultados", List.of());
            return "busqueda/buscar";
        }

        FiltroBusqueda filtro = new FiltroBusqueda(texto, tipo, competicionId, equipoId, etapaId,
                maxPosicion, fechaDesde, fechaHasta, orden);
        model.addAttribute("resultados", busquedaService.buscar(filtro));

        return "busqueda/buscar";
    }
}
