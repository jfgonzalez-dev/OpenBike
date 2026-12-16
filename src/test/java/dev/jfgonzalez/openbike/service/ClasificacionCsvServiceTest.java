package dev.jfgonzalez.openbike.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.model.Corredor;
import dev.jfgonzalez.openbike.model.Equipo;
import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.repository.ClasificacionRepository;

class ClasificacionCsvServiceTest {

    @Test
    void exportaClasificacionesFiltradasOrdenadasYEscapadas() {
        ClasificacionRepository repository = mock(ClasificacionRepository.class);
        ClasificacionService clasificacionService = new ClasificacionService(repository);

        Etapa etapa = new Etapa();
        etapa.setId(5L);
        etapa.setNombre("Etapa; especial");

        Equipo equipo = new Equipo();
        equipo.setNombre("Equipo \"A\"");
        Corredor corredor = new Corredor();
        corredor.setId(9L);
        corredor.setNombre("Ana");
        corredor.setEquipo(equipo);

        Clasificacion segunda = crearClasificacion(2L, 2L, etapa, corredor);
        Clasificacion primera = crearClasificacion(1L, 1L, etapa, corredor);
        Etapa otraEtapa = new Etapa();
        otraEtapa.setId(6L);
        Clasificacion noIncluida = crearClasificacion(3L, 1L, otraEtapa, corredor);
        when(repository.findAll()).thenReturn(List.of(segunda, noIncluida, primera));

        ClasificacionCsvService service = new ClasificacionCsvService(clasificacionService);
        String csv = new String(service.exportar(5L), StandardCharsets.UTF_8);

        assertEquals("\uFEFFID;Etapa;ID etapa;Corredor;ID corredor;Equipo;Posicion\n"
                + "1;\"Etapa; especial\";5;Ana;9;\"Equipo \"\"A\"\"\";1\n"
                + "2;\"Etapa; especial\";5;Ana;9;\"Equipo \"\"A\"\"\";2\n", csv);
        assertEquals("clasificacion_etapa_5.csv", service.nombreArchivo(5L));
        assertEquals("clasificacion_global.csv", service.nombreArchivo(null));
    }

    private Clasificacion crearClasificacion(Long id, Long posicion, Etapa etapa, Corredor corredor) {
        Clasificacion clasificacion = new Clasificacion();
        clasificacion.setId(id);
        clasificacion.setPosicion(posicion);
        clasificacion.setEtapa(etapa);
        clasificacion.setCorredor(corredor);
        return clasificacion;
    }
}
