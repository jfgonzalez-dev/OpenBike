package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.repository.ClasificacionRepository;

@Service 
public class ClasificacionService {

    private final ClasificacionRepository clasificacionRepository;

    public ClasificacionService(ClasificacionRepository clasificacionRepository) {
        this.clasificacionRepository = clasificacionRepository;
    }

    public List<Clasificacion> getAll() {
        return clasificacionRepository.findAll();
    }
}
