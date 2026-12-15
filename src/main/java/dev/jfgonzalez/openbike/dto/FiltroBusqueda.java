package dev.jfgonzalez.openbike.dto;

import java.time.LocalDate;

/**
 * Todo lo que el usuario puede rellenar en el formulario de busqueda.
 * Los Long y las fechas pueden ser null (= "no filtrar por eso").
 */
public record FiltroBusqueda(
        String texto,         // lo que escribe en el buscador
        String tipo,          // TODOS, COMPETICION, ETAPA, LOCALIZACION, EQUIPO o CORREDOR
        Long competicionId,   // filtro para etapas y localizaciones
        Long equipoId,        // filtro para corredores
        Long etapaId,         // filtro para localizaciones y corredores
        Long maxPosicion,     // "los N primeros" (solo corredores)
        LocalDate fechaDesde, // rango de fechas: desde (incluida)
        LocalDate fechaHasta, // rango de fechas: hasta (incluida)
        String orden) {       // "az", "za", "posicion", "fecha" o "fechaDesc"
}
