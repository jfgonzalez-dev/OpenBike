package dev.jfgonzalez.openbike.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.jfgonzalez.openbike.dto.FiltroBusqueda;
import dev.jfgonzalez.openbike.dto.ResultadoBusqueda;
import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.model.Competicion;
import dev.jfgonzalez.openbike.model.Corredor;
import dev.jfgonzalez.openbike.model.Equipo;
import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.model.Localizacion;

/**
 * Tests de BusquedaService sin base de datos.
 * Los servicios de los que depende se sustituyen por versiones que devuelven datos de prueba
 * (clases anonimas que sobreescriben getAll()).
 */
class BusquedaServiceTest {

    private BusquedaService busquedaService;

    @BeforeEach
    void preparaDatos() {
        // Competiciones
        Competicion norte = competicion(1L, "Vuelta Norte");
        Competicion sur = competicion(2L, "Vuelta Sur");

        // Etapas
        Etapa e1 = etapa(1L, "Etapa 1: Oviedo", norte, LocalDate.of(2026, 7, 1));
        Etapa e2 = etapa(2L, "Etapa 2: Gijón", norte, LocalDate.of(2026, 7, 2));
        Etapa e3 = etapa(3L, "Etapa 1: Sevilla", sur, LocalDate.of(2026, 8, 10));

        // Localizaciones
        Localizacion l1 = localizacion(1L, "Calle Mayor", e1);
        Localizacion l2 = localizacion(2L, "Plaza Álvarez", e3);

        // Equipos y corredores
        Equipo equipoNorte = equipo(1L, "Equipo Norte");
        Equipo equipoSur = equipo(2L, "Equipo Sur");
        Corredor alvaro = corredor(1L, "Álvaro Ruiz", equipoNorte);
        Corredor beatriz = corredor(2L, "Beatriz Gómez", equipoNorte);
        Corredor carlos = corredor(3L, "Carlos Pérez", equipoSur);
        Corredor alba = corredor(4L, "Alba Torres", equipoSur);

        // Clasificaciones: etapa 1 -> Carlos, Álvaro, Alba, Beatriz. Etapa 2 -> Álvaro
        List<Clasificacion> clasificaciones = List.of(
                clasificacion(1L, 1L, carlos, e1),
                clasificacion(2L, 2L, alvaro, e1),
                clasificacion(3L, 3L, alba, e1),
                clasificacion(4L, 4L, beatriz, e1),
                clasificacion(5L, 1L, alvaro, e2));

        List<Competicion> competiciones = List.of(norte, sur);
        List<Etapa> etapas = List.of(e1, e2, e3);
        List<Localizacion> localizaciones = List.of(l1, l2);
        List<Equipo> equipos = List.of(equipoNorte, equipoSur);
        List<Corredor> corredores = List.of(alvaro, beatriz, carlos, alba);

        busquedaService = new BusquedaService(
                new CompeticionService(null) {
                    @Override
                    public List<Competicion> getAll() {
                        return competiciones;
                    }
                },
                new EtapaService(null) {
                    @Override
                    public List<Etapa> getAll() {
                        return etapas;
                    }
                },
                new LocalizacionService(null) {
                    @Override
                    public List<Localizacion> getAll() {
                        return localizaciones;
                    }
                },
                new EquipoService(null) {
                    @Override
                    public List<Equipo> getAll() {
                        return equipos;
                    }
                },
                new CorredorService(null) {
                    @Override
                    public List<Corredor> getAll() {
                        return corredores;
                    }
                },
                new ClasificacionService(null) {
                    @Override
                    public List<Clasificacion> getAll() {
                        return clasificaciones;
                    }
                });
    }

    @Test
    void ignoraMayusculasYTildes() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("ALVARO", "CORREDOR", null, null, null, null, "az"));

        assertEquals(1, r.size());
        assertEquals("Álvaro Ruiz", r.get(0).nombre());
    }

    @Test
    void todosBuscaEnVariosTiposYOrdenaAZ() {
        // "alva" esta en "Álvaro Ruiz" (corredor) y en "Plaza Álvarez" (localizacion)
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("alva", "TODOS", null, null, null, null, "az"));

        assertEquals(2, r.size());
        assertEquals("Álvaro Ruiz", r.get(0).nombre());
        assertEquals("Plaza Álvarez", r.get(1).nombre());
    }

    @Test
    void filtraEtapasPorCompeticion() {
        List<ResultadoBusqueda> norte = busquedaService.buscar(filtro("", "ETAPA", 1L, null, null, null, "az"));
        List<ResultadoBusqueda> sur = busquedaService.buscar(filtro("", "ETAPA", 2L, null, null, null, "az"));

        assertEquals(2, norte.size());
        assertEquals(1, sur.size());
        assertEquals("Etapa 1: Sevilla", sur.get(0).nombre());
    }

    @Test
    void filtraCorredoresPorEquipo() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "CORREDOR", null, 1L, null, null, "az"));

        assertEquals(2, r.size());
        assertEquals("Álvaro Ruiz", r.get(0).nombre());
        assertEquals("Beatriz Gómez", r.get(1).nombre());
    }

    @Test
    void top3DeUnaEtapaOrdenadoPorPosicion() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "CORREDOR", null, null, 1L, 3L, "posicion"));

        assertEquals(3, r.size());
        assertEquals("Carlos Pérez", r.get(0).nombre());
        assertEquals(1L, r.get(0).posicion());
        assertEquals("Álvaro Ruiz", r.get(1).nombre());
        assertEquals("Alba Torres", r.get(2).nombre());
        assertEquals(3L, r.get(2).posicion());
    }

    @Test
    void combinaEquipoEtapaYPosicion() {
        // Equipo Sur (Carlos y Alba), etapa 1, top 3 -> posiciones 1 y 3
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "CORREDOR", null, 2L, 1L, 3L, "posicion"));

        assertEquals(2, r.size());
        assertEquals("Carlos Pérez", r.get(0).nombre());
        assertEquals("Alba Torres", r.get(1).nombre());
    }

    @Test
    void filtraLocalizacionesPorEtapa() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "LOCALIZACION", null, null, 3L, null, "az"));

        assertEquals(1, r.size());
        assertEquals("Plaza Álvarez", r.get(0).nombre());
    }

    @Test
    void conTodosSeIgnoranLosFiltrosAvanzados() {
        // 2 competiciones + 3 etapas + 2 localizaciones + 2 equipos + 4 corredores = 13
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "TODOS", 1L, 1L, 1L, 1L, "az"));

        assertEquals(13, r.size());
    }

    @Test
    void ordenZADaLaVueltaALaLista() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("", "EQUIPO", null, null, null, null, "za"));

        assertEquals("Equipo Sur", r.get(0).nombre());
        assertEquals("Equipo Norte", r.get(1).nombre());
    }

    @Test
    void sinCoincidenciasDevuelveListaVacia() {
        List<ResultadoBusqueda> r = busquedaService.buscar(filtro("zzzz", "TODOS", null, null, null, null, "az"));

        assertTrue(r.isEmpty());
    }

    @Test
    void filtraEtapasPorRangoDeFechas() {
        // 1 y 2 de julio: las dos etapas de la Vuelta Norte (la de Sevilla es en agosto)
        List<ResultadoBusqueda> r = busquedaService.buscar(
                filtroFechas("ETAPA", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31), "fecha"));

        assertEquals(2, r.size());
        assertEquals("Etapa 1: Oviedo", r.get(0).nombre());
        assertEquals(LocalDate.of(2026, 7, 1), r.get(0).fecha());
        assertEquals("Etapa 2: Gijón", r.get(1).nombre());
    }

    @Test
    void elRangoDeFechasIncluyeLosExtremos() {
        List<ResultadoBusqueda> r = busquedaService.buscar(
                filtroFechas("ETAPA", LocalDate.of(2026, 7, 2), LocalDate.of(2026, 8, 10), "fecha"));

        assertEquals(2, r.size()); // 2 de julio y 10 de agosto
        assertEquals("Etapa 2: Gijón", r.get(0).nombre());
        assertEquals("Etapa 1: Sevilla", r.get(1).nombre());
    }

    @Test
    void rangoConSoloFechaDesdeOSoloFechaHasta() {
        List<ResultadoBusqueda> desde = busquedaService.buscar(
                filtroFechas("ETAPA", LocalDate.of(2026, 8, 1), null, "az"));
        List<ResultadoBusqueda> hasta = busquedaService.buscar(
                filtroFechas("ETAPA", null, LocalDate.of(2026, 7, 1), "az"));

        assertEquals(1, desde.size());
        assertEquals("Etapa 1: Sevilla", desde.get(0).nombre());
        assertEquals(1, hasta.size());
        assertEquals("Etapa 1: Oviedo", hasta.get(0).nombre());
    }

    @Test
    void filtraCompeticionesYLocalizacionesPorFechas() {
        // Solo la Vuelta Sur tiene una etapa en agosto
        List<ResultadoBusqueda> competiciones = busquedaService.buscar(
                filtroFechas("COMPETICION", LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31), "az"));
        List<ResultadoBusqueda> localizaciones = busquedaService.buscar(
                filtroFechas("LOCALIZACION", LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31), "az"));

        assertEquals(1, competiciones.size());
        assertEquals("Vuelta Sur", competiciones.get(0).nombre());
        assertEquals(LocalDate.of(2026, 8, 10), competiciones.get(0).fecha());
        assertEquals(1, localizaciones.size());
        assertEquals("Plaza Álvarez", localizaciones.get(0).nombre());
    }

    @Test
    void combinaTextoCompeticionYFechas() {
        // texto "etapa 1" + Vuelta Norte + julio -> solo "Etapa 1: Oviedo"
        FiltroBusqueda f = new FiltroBusqueda("etapa 1", "ETAPA", 1L, null, null, null,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31), "az");
        List<ResultadoBusqueda> r = busquedaService.buscar(f);

        assertEquals(1, r.size());
        assertEquals("Etapa 1: Oviedo", r.get(0).nombre());
    }

    @Test
    void corredoresEnUnRangoDeFechasConSuMejorPosicion() {
        // Etapas de julio: Álvaro sale en la 1 (pos 2) y en la 2 (pos 1). Su mejor posicion es la 1.
        FiltroBusqueda f = new FiltroBusqueda("", "CORREDOR", null, null, null, 2L,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31), "posicion");
        List<ResultadoBusqueda> r = busquedaService.buscar(f);

        // top 2 en julio: Carlos (1 en la etapa 1) y Álvaro (1 en la etapa 2, 2 en la etapa 1)
        assertEquals(2, r.size());
        assertEquals("Álvaro Ruiz", r.get(0).nombre());
        assertEquals(1L, r.get(0).posicion());
        assertEquals("Carlos Pérez", r.get(1).nombre());
    }

    @Test
    void ordenaPorFechaAscendenteYDescendente() {
        List<ResultadoBusqueda> asc = busquedaService.buscar(filtroFechas("ETAPA", null, null, "fecha"));
        List<ResultadoBusqueda> desc = busquedaService.buscar(filtroFechas("ETAPA", null, null, "fechaDesc"));

        assertEquals("Etapa 1: Oviedo", asc.get(0).nombre());
        assertEquals("Etapa 1: Sevilla", asc.get(2).nombre());
        assertEquals("Etapa 1: Sevilla", desc.get(0).nombre());
        assertEquals("Etapa 1: Oviedo", desc.get(2).nombre());
    }

    @Test
    void normalizarQuitaTildesYMayusculas() {
        assertEquals("alvaro", BusquedaService.normalizar("  Álvaro "));
        assertEquals("", BusquedaService.normalizar(null));
    }

    // ---------- metodos para crear datos de prueba sin escribir tanto ----------

    private FiltroBusqueda filtro(String texto, String tipo, Long competicionId, Long equipoId,
            Long etapaId, Long maxPosicion, String orden) {
        return new FiltroBusqueda(texto, tipo, competicionId, equipoId, etapaId, maxPosicion, null, null, orden);
    }

    private FiltroBusqueda filtroFechas(String tipo, LocalDate desde, LocalDate hasta, String orden) {
        return new FiltroBusqueda("", tipo, null, null, null, null, desde, hasta, orden);
    }

    private Competicion competicion(Long id, String nombre) {
        Competicion c = new Competicion();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    private Etapa etapa(Long id, String nombre, Competicion competicion, LocalDate fecha) {
        Etapa e = new Etapa();
        e.setId(id);
        e.setNombre(nombre);
        e.setFecha(fecha);
        competicion.addEtapa(e);
        return e;
    }

    private Localizacion localizacion(Long id, String nombre, Etapa etapa) {
        Localizacion l = new Localizacion();
        l.setId(id);
        l.setNombre(nombre);
        etapa.addLocalizacion(l);
        return l;
    }

    private Equipo equipo(Long id, String nombre) {
        Equipo e = new Equipo();
        e.setId(id);
        e.setNombre(nombre);
        return e;
    }

    private Corredor corredor(Long id, String nombre, Equipo equipo) {
        Corredor c = new Corredor();
        c.setId(id);
        c.setNombre(nombre);
        equipo.addCorredor(c);
        return c;
    }

    private Clasificacion clasificacion(Long id, Long posicion, Corredor corredor, Etapa etapa) {
        Clasificacion c = new Clasificacion();
        c.setId(id);
        c.setPosicion(posicion);
        c.setCorredor(corredor);
        etapa.addClasificacion(c);
        return c;
    }
}
