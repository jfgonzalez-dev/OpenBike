package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Clasificacion;

public interface ClasificacionRepository extends JpaRepository<Clasificacion,Long>{
    
}
