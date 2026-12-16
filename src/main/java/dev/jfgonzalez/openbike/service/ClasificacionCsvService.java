package dev.jfgonzalez.openbike.service;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.model.Clasificacion;

@Service
public class ClasificacionCsvService {

    private static final String CABECERA = "ID;Etapa;ID etapa;Corredor;ID corredor;Equipo;Posicion\n";

    private final ClasificacionService clasificacionService;

    public ClasificacionCsvService(ClasificacionService clasificacionService) {
        this.clasificacionService = clasificacionService;
    }

    @Transactional(readOnly = true)
    public byte[] exportar(Long etapaId) {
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

        StringBuilder csv = new StringBuilder("\uFEFF").append(CABECERA);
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

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public String nombreArchivo(Long etapaId) {
        return etapaId == null
                ? "clasificacion_global.csv"
                : "clasificacion_etapa_" + etapaId + ".csv";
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
