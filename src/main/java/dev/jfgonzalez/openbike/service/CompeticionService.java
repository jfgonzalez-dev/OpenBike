package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Competicion;
import dev.jfgonzalez.openbike.repository.CompeticionRepository;

@Service 
public class CompeticionService {
    
    private final CompeticionRepository competicionRepository;

    public CompeticionService(CompeticionRepository competicionRepository) {
        this.competicionRepository = competicionRepository;
    }

    public List<Competicion> getAll() {
        return competicionRepository.findAll();
    }

    public long count() {
        return competicionRepository.count();
    }
}
