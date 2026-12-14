package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Seguimiento;
import dev.jfgonzalez.openbike.repository.SeguimientoRepository;

@Service
public class SeguimientoService {

    private final SeguimientoRepository seguimientoRepository;

    public SeguimientoService(SeguimientoRepository seguimientoRepository) {
        this.seguimientoRepository = seguimientoRepository;
    }

    public List<Seguimiento> getAll() {
        return seguimientoRepository.findAll();
    }
    
    public long count() {
        return seguimientoRepository.count();
    }
}
