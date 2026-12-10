package dev.jfgonzalez.openbike.dto;

import java.util.List;

/**
 * Datos del tiempo ya "limpios" para usarlos en la vista.
 * Java crea solo el constructor y los getters (ciudad(), temperatura()...).
 */
public record Tiempo(
        String ciudad,
        String pais,
        double latitud,
        double longitud,
        String hora,
        double temperatura,      // °C
        double precipitacion,    // mm
        double viento,           // km/h
        double rachas,           // km/h
        String direccionViento,  // N, NE, E...
        List<Dia> dias) {

    /** Resumen de un dia de la prevision */
    public record Dia(
            String fecha,
            double tempMin,
            double tempMax,
            double lluviaMm,
            int probLluvia,      // %
            double vientoMax) {
    }
}
