package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.dto.EtapaResumen;
import dev.jfgonzalez.openbike.repository.CompeticionRepository;
import dev.jfgonzalez.openbike.repository.CorredorRepository;
import dev.jfgonzalez.openbike.repository.EquipoRepository;
import dev.jfgonzalez.openbike.repository.EtapaRepository;

@Service
public class DashboardService {

    private final CompeticionRepository competicionRepository;
    private final EtapaRepository etapaRepository;
    private final CorredorRepository corredorRepository;
    private final EquipoRepository equipoRepository;

    public DashboardService(CompeticionRepository competicionRepository,
                            EtapaRepository etapaRepository,
                            CorredorRepository corredorRepository,
                            EquipoRepository equipoRepository) {
        this.competicionRepository = competicionRepository;
        this.etapaRepository = etapaRepository;
        this.corredorRepository = corredorRepository;
        this.equipoRepository = equipoRepository;
    }

    public long totalCompeticiones() {
        return competicionRepository.count();
    }

    public long totalEtapas() {
        return etapaRepository.count();
    }

    public long totalCorredores() {
        return corredorRepository.count();
    }

    public long totalEquipos() {
        return equipoRepository.count();
    }

    @Transactional(readOnly = true)
    public List<EtapaResumen> ultimasEtapas() {
        return etapaRepository.findTop5ByOrderByIdDesc().stream()
                .map(e -> new EtapaResumen(e.getId(), e.getNombre(), e.getCompeticion().getNombre()))
                .toList();
    }
}