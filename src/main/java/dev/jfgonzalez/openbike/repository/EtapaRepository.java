package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Etapa;

public interface EtapaRepository extends JpaRepository<Etapa,Long> {
    
}
