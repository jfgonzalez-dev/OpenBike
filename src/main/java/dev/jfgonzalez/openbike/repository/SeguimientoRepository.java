package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Seguimiento;

public interface SeguimientoRepository extends JpaRepository<Seguimiento,Long> {
    
}
