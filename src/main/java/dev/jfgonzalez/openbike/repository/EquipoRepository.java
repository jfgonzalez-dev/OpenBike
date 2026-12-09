package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Equipo;

public interface EquipoRepository extends JpaRepository<Equipo,Long> {
    
}
