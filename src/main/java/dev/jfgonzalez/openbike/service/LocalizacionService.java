package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.dto.LocalizacionDto;
import dev.jfgonzalez.openbike.model.Localizacion;
import dev.jfgonzalez.openbike.repository.LocalizacionRepository;

@Service 
public class LocalizacionService {
    
    private final LocalizacionRepository localizacionRepository;

    public LocalizacionService(LocalizacionRepository localizacionRepository) {
        this.localizacionRepository = localizacionRepository;
    }

    public List<Localizacion> getAll() {
        return localizacionRepository.findAll();
    }

    public List<LocalizacionDto> getByEtapa(Long etapaId) {
        return localizacionRepository.findByEtapa_IdOrderByOrdenAsc(etapaId)
                .stream()
                .map(LocalizacionDto::from)
                .toList();
    }
}