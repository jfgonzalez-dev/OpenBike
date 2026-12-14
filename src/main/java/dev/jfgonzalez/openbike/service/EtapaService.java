package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.repository.EtapaRepository;

@Service 
public class EtapaService {
    
    private final EtapaRepository etapaRepository;

    public EtapaService(EtapaRepository etapaRepository) {
        this.etapaRepository = etapaRepository;
    }

    public List<Etapa> getAll() {
        return etapaRepository.findAll();
    }

    public long count() {
        return etapaRepository.count();
    }
}
