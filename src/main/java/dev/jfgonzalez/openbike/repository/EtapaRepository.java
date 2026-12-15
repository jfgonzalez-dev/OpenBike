package dev.jfgonzalez.openbike.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Etapa;

public interface EtapaRepository extends JpaRepository<Etapa,Long> {

    List<Etapa> findByNombreContainingIgnoreCase(String nombre);

    List<Etapa> findTop5ByOrderByIdDesc();

}