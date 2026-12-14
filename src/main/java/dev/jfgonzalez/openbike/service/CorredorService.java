package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Corredor;
import dev.jfgonzalez.openbike.repository.CorredorRepository;

@Service 
public class CorredorService {
    
    private final CorredorRepository corredorRepository;

    public CorredorService(CorredorRepository corredorRepository) {
        this.corredorRepository = corredorRepository;
    }

    public List<Corredor> getAll() {
        return corredorRepository.findAll();
    }

    public long count() {
        return corredorRepository.count();
    }
}
