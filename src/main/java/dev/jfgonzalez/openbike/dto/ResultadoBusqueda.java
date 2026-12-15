package dev.jfgonzalez.openbike.dto;

import java.time.LocalDate;

/**
 * Una fila del resultado de la busqueda.
 * Sirve para cualquier tipo (competicion, etapa, equipo...), asi la vista pinta una sola tabla.
 */
public record ResultadoBusqueda(
        String tipo,       // "Competición", "Etapa", "Equipo"...
        Long id,
        String nombre,
        String detalle,    // texto extra: equipo del corredor, competicion de la etapa...
        Long posicion,     // solo corredores filtrados por posicion/etapa/fechas (si no, null)
        LocalDate fecha) { // fecha de la etapa (o inicio de la competicion). Puede ser null
}
