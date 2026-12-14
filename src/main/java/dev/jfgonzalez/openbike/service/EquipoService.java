package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Equipo;
import dev.jfgonzalez.openbike.repository.EquipoRepository;

@Service 
public class EquipoService {
    
    private final EquipoRepository equipoRepository;

    public EquipoService(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    public List<Equipo> getAll() {
        return equipoRepository.findAll();
    }

    public long count() {
        return equipoRepository.count();
    }
}
