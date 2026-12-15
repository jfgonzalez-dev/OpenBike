package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.dto.BusquedaResultado;
import dev.jfgonzalez.openbike.dto.CorredorResumen;
import dev.jfgonzalez.openbike.dto.EtapaResumen;
import dev.jfgonzalez.openbike.dto.NombreItem;
import dev.jfgonzalez.openbike.repository.CompeticionRepository;
import dev.jfgonzalez.openbike.repository.CorredorRepository;
import dev.jfgonzalez.openbike.repository.EquipoRepository;
import dev.jfgonzalez.openbike.repository.EtapaRepository;

@Service
public class BusquedaService {

    private final CompeticionRepository competicionRepository;
    private final EtapaRepository etapaRepository;
    private final CorredorRepository corredorRepository;
    private final EquipoRepository equipoRepository;

    public BusquedaService(CompeticionRepository competicionRepository,
                           EtapaRepository etapaRepository,
                           CorredorRepository corredorRepository,
                           EquipoRepository equipoRepository) {
        this.competicionRepository = competicionRepository;
        this.etapaRepository = etapaRepository;
        this.corredorRepository = corredorRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional(readOnly = true)
    public BusquedaResultado buscar(String termino) {
        String t = termino == null ? "" : termino.trim();
        if (t.isEmpty()) {
            return new BusquedaResultado(List.of(), List.of(), List.of(), List.of());
        }

        List<NombreItem> competiciones = competicionRepository.findByNombreContainingIgnoreCase(t).stream()
                .map(c -> new NombreItem(c.getId(), c.getNombre()))
                .toList();

        List<EtapaResumen> etapas = etapaRepository.findByNombreContainingIgnoreCase(t).stream()
                .map(e -> new EtapaResumen(e.getId(), e.getNombre(), e.getCompeticion().getNombre()))
                .toList();

        List<CorredorResumen> corredores = corredorRepository.findByNombreContainingIgnoreCase(t).stream()
                .map(c -> new CorredorResumen(c.getId(), c.getNombre(), c.getEquipo().getNombre()))
                .toList();

        List<NombreItem> equipos = equipoRepository.findByNombreContainingIgnoreCase(t).stream()
                .map(e -> new NombreItem(e.getId(), e.getNombre()))
                .toList();

        return new BusquedaResultado(competiciones, etapas, corredores, equipos);
    }
}