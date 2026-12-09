package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Localizacion;

public interface LocalizacionRepository extends JpaRepository<Localizacion,Long> {
    
}
