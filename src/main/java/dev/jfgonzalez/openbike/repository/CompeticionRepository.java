package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Competicion;

public interface CompeticionRepository extends JpaRepository<Competicion,Long> {
    
}