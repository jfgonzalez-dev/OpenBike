package dev.jfgonzalez.openbike.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.dto.FiltroBusqueda;
import dev.jfgonzalez.openbike.dto.Opcion;
import dev.jfgonzalez.openbike.dto.ResultadoBusqueda;
import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.model.Competicion;
import dev.jfgonzalez.openbike.model.Corredor;
import dev.jfgonzalez.openbike.model.Equipo;
import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.model.Localizacion;

/**
 * Servicio de busqueda y filtrado avanzado.
 * Reutiliza los servicios que ya existen (getAll) y filtra en Java con bucles,
 * asi no hace falta tocar ningun repository.
 *
 * Se puede combinar a la vez: texto, competicion, equipo, etapa, posicion y rango de fechas.
 * Despues se ordena por nombre, posicion o fecha.
 *
 * Esta marcado como @Transactional(readOnly = true) para poder leer las relaciones LAZY
 * (etapa.getCompeticion(), corredor.getEquipo()...) sin que salte LazyInitializationException.
 */
@Service
public class BusquedaService {

    private final CompeticionService competicionService;
    private final EtapaService etapaService;
    private final LocalizacionService localizacionService;
    private final EquipoService equipoService;
    private final CorredorService corredorService;
    private final ClasificacionService clasificacionService;

    public BusquedaService(
            CompeticionService competicionService,
            EtapaService etapaService,
            LocalizacionService localizacionService,
            EquipoService equipoService,
            CorredorService corredorService,
            ClasificacionService clasificacionService) {
        this.competicionService = competicionService;
        this.etapaService = etapaService;
        this.localizacionService = localizacionService;
        this.equipoService = equipoService;
        this.corredorService = corredorService;
        this.clasificacionService = clasificacionService;
    }

    /**
     * Busca segun el filtro.
     * Con tipo TODOS solo se usa el texto (los demas filtros son para cuando eliges un tipo concreto).
     */
    @Transactional(readOnly = true)
    public List<ResultadoBusqueda> buscar(FiltroBusqueda filtro) {
        String tipo = filtro.tipo() == null ? "TODOS" : filtro.tipo();
        boolean todos = tipo.equals("TODOS");
        String texto = normalizar(filtro.texto());

        // Con TODOS ignoramos los filtros avanzados
        Long competicionId = todos ? null : filtro.competicionId();
        Long equipoId = todos ? null : filtro.equipoId();
        Long etapaId = todos ? null : filtro.etapaId();
        Long maxPosicion = todos ? null : filtro.maxPosicion();
        LocalDate desde = todos ? null : filtro.fechaDesde();
        LocalDate hasta = todos ? null : filtro.fechaHasta();

        List<ResultadoBusqueda> resultados = new ArrayList<>();

        if (todos || tipo.equals("COMPETICION")) {
            resultados.addAll(buscarCompeticiones(texto, desde, hasta));
        }
        if (todos || tipo.equals("ETAPA")) {
            resultados.addAll(buscarEtapas(texto, competicionId, desde, hasta));
        }
        if (todos || tipo.equals("LOCALIZACION")) {
            resultados.addAll(buscarLocalizaciones(texto, competicionId, etapaId, desde, hasta));
        }
        if (todos || tipo.equals("EQUIPO")) {
            resultados.addAll(buscarEquipos(texto));
        }
        if (todos || tipo.equals("CORREDOR")) {
            resultados.addAll(buscarCorredores(texto, equipoId, etapaId, maxPosicion, desde, hasta));
        }

        resultados.sort(crearOrden(filtro.orden()));
        return resultados;
    }

    // ------------------------- busqueda por tipo -------------------------

    private List<ResultadoBusqueda> buscarCompeticiones(String texto, LocalDate desde, LocalDate hasta) {
        List<ResultadoBusqueda> lista = new ArrayList<>();
        for (Competicion c : competicionService.getAll()) {
            if (!coincide(c.getNombre(), texto)) {
                continue;
            }
            // Si hay rango de fechas, la competicion vale si ALGUNA de sus etapas cae dentro
            if (hayRango(desde, hasta) && !tieneEtapaEnRango(c, desde, hasta)) {
                continue;
            }
            lista.add(new ResultadoBusqueda("Competición", c.getId(), c.getNombre(),
                    c.getEtapas().size() + " etapas", null, fechaInicio(c)));
        }
        return lista;
    }

    private List<ResultadoBusqueda> buscarEtapas(String texto, Long competicionId, LocalDate desde, LocalDate hasta) {
        List<ResultadoBusqueda> lista = new ArrayList<>();
        for (Etapa e : etapaService.getAll()) {
            if (competicionId != null && !Objects.equals(e.getCompeticion().getId(), competicionId)) {
                continue; // no es de la competicion elegida
            }
            if (!enRango(e.getFecha(), desde, hasta)) {
                continue;
            }
            if (coincide(e.getNombre(), texto)) {
                lista.add(new ResultadoBusqueda("Etapa", e.getId(), e.getNombre(),
                        "Competición: " + e.getCompeticion().getNombre(), null, e.getFecha()));
            }
        }
        return lista;
    }

    private List<ResultadoBusqueda> buscarLocalizaciones(String texto, Long competicionId, Long etapaId,
            LocalDate desde, LocalDate hasta) {
        List<ResultadoBusqueda> lista = new ArrayList<>();
        for (Localizacion l : localizacionService.getAll()) {
            Etapa etapa = l.getEtapa();
            if (competicionId != null && !Objects.equals(etapa.getCompeticion().getId(), competicionId)) {
                continue;
            }
            if (etapaId != null && !Objects.equals(etapa.getId(), etapaId)) {
                continue;
            }
            // la localizacion no tiene fecha propia: usamos la de su etapa
            if (!enRango(etapa.getFecha(), desde, hasta)) {
                continue;
            }
            if (coincide(l.getNombre(), texto)) {
                lista.add(new ResultadoBusqueda("Localización", l.getId(), l.getNombre(),
                        etapa.getNombre() + " (" + etapa.getCompeticion().getNombre() + ")", null, etapa.getFecha()));
            }
        }
        return lista;
    }

    private List<ResultadoBusqueda> buscarEquipos(String texto) {
        List<ResultadoBusqueda> lista = new ArrayList<>();
        for (Equipo e : equipoService.getAll()) {
            if (coincide(e.getNombre(), texto)) {
                lista.add(new ResultadoBusqueda("Equipo", e.getId(), e.getNombre(),
                        e.getCorredores().size() + " corredores", null, null));
            }
        }
        return lista;
    }

    private List<ResultadoBusqueda> buscarCorredores(String texto, Long equipoId, Long etapaId, Long maxPosicion,
            LocalDate desde, LocalDate hasta) {
        List<ResultadoBusqueda> lista = new ArrayList<>();

        boolean usaClasificaciones = etapaId != null || maxPosicion != null || hayRango(desde, hasta);

        if (!usaClasificaciones) {
            // Solo texto y/o equipo: recorremos los corredores
            for (Corredor c : corredorService.getAll()) {
                if (cumpleCorredor(c, texto, equipoId)) {
                    lista.add(new ResultadoBusqueda("Corredor", c.getId(), c.getNombre(),
                            "Equipo: " + c.getEquipo().getNombre(), null, null));
                }
            }
            return lista;
        }

        // Etapa, posicion o fechas: la informacion esta en las clasificaciones.
        // Un corredor puede salir en varias etapas, asi que nos quedamos con su MEJOR posicion.
        Map<Long, ResultadoBusqueda> mejores = new LinkedHashMap<>();
        for (Clasificacion cl : clasificacionService.getAll()) {
            Etapa etapa = cl.getEtapa();
            if (etapaId != null && !Objects.equals(etapa.getId(), etapaId)) {
                continue;
            }
            if (!enRango(etapa.getFecha(), desde, hasta)) {
                continue;
            }
            if (maxPosicion != null && cl.getPosicion() > maxPosicion) {
                continue; // se pasa del "top N"
            }
            Corredor c = cl.getCorredor();
            if (!cumpleCorredor(c, texto, equipoId)) {
                continue;
            }

            ResultadoBusqueda actual = mejores.get(c.getId());
            if (actual == null || cl.getPosicion() < actual.posicion()) {
                mejores.put(c.getId(), new ResultadoBusqueda("Corredor", c.getId(), c.getNombre(),
                        "Equipo: " + c.getEquipo().getNombre(), cl.getPosicion(), etapa.getFecha()));
            }
        }
        lista.addAll(mejores.values());
        return lista;
    }

    private boolean cumpleCorredor(Corredor c, String texto, Long equipoId) {
        if (equipoId != null && !Objects.equals(c.getEquipo().getId(), equipoId)) {
            return false;
        }
        return coincide(c.getNombre(), texto);
    }

    // ------------------------- opciones para los select -------------------------

    @Transactional(readOnly = true)
    public List<Opcion> getOpcionesCompeticiones() {
        List<Opcion> opciones = new ArrayList<>();
        for (Competicion c : competicionService.getAll()) {
            opciones.add(new Opcion(c.getId(), c.getNombre()));
        }
        return opciones;
    }

    @Transactional(readOnly = true)
    public List<Opcion> getOpcionesEtapas() {
        List<Opcion> opciones = new ArrayList<>();
        for (Etapa e : etapaService.getAll()) {
            opciones.add(new Opcion(e.getId(), e.getCompeticion().getNombre() + " - " + e.getNombre()));
        }
        return opciones;
    }

    @Transactional(readOnly = true)
    public List<Opcion> getOpcionesEquipos() {
        List<Opcion> opciones = new ArrayList<>();
        for (Equipo e : equipoService.getAll()) {
            opciones.add(new Opcion(e.getId(), e.getNombre()));
        }
        return opciones;
    }

    // ------------------------- fechas -------------------------

    private boolean hayRango(LocalDate desde, LocalDate hasta) {
        return desde != null || hasta != null;
    }

    /**
     * true si la fecha esta dentro del rango (ambos extremos incluidos).
     * Si no hay rango, todo vale. Si hay rango y la fecha es null, no vale.
     */
    private boolean enRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        if (!hayRango(desde, hasta)) {
            return true;
        }
        if (fecha == null) {
            return false;
        }
        if (desde != null && fecha.isBefore(desde)) {
            return false;
        }
        if (hasta != null && fecha.isAfter(hasta)) {
            return false;
        }
        return true;
    }

    private boolean tieneEtapaEnRango(Competicion c, LocalDate desde, LocalDate hasta) {
        for (Etapa e : c.getEtapas()) {
            if (enRango(e.getFecha(), desde, hasta)) {
                return true;
            }
        }
        return false;
    }

    /** La fecha de inicio de una competicion es la de su primera etapa (null si ninguna tiene fecha). */
    private LocalDate fechaInicio(Competicion c) {
        LocalDate inicio = null;
        for (Etapa e : c.getEtapas()) {
            if (e.getFecha() != null && (inicio == null || e.getFecha().isBefore(inicio))) {
                inicio = e.getFecha();
            }
        }
        return inicio;
    }

    // ------------------------- orden y utilidades -------------------------

    /** Ordena segun el valor del desplegable: "az" (por defecto), "za", "posicion", "fecha" o "fechaDesc". */
    private Comparator<ResultadoBusqueda> crearOrden(String orden) {
        Comparator<ResultadoBusqueda> porNombre = Comparator.comparing(r -> normalizar(r.nombre()));

        if ("za".equals(orden)) {
            return porNombre.reversed();
        }
        if ("posicion".equals(orden)) {
            // los que no tienen posicion (null) se van al final
            return Comparator.comparing(ResultadoBusqueda::posicion, Comparator.nullsLast(Comparator.<Long>naturalOrder()))
                    .thenComparing(porNombre);
        }
        if ("fecha".equals(orden)) {
            // la mas antigua primero; sin fecha al final
            return Comparator.comparing(ResultadoBusqueda::fecha, Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
                    .thenComparing(porNombre);
        }
        if ("fechaDesc".equals(orden)) {
            // la mas reciente primero; sin fecha al final
            return Comparator.comparing(ResultadoBusqueda::fecha, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder()))
                    .thenComparing(porNombre);
        }
        return porNombre;
    }

    /** true si el nombre contiene el texto (sin importar mayusculas ni tildes). */
    private boolean coincide(String nombre, String textoNormalizado) {
        return normalizar(nombre).contains(textoNormalizado);
    }

    /** Pasa a minusculas y quita las tildes: "Álvaro" -> "alvaro". null -> "". */
    static String normalizar(String s) {
        if (s == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase().trim();
    }
}
