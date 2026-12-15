package dev.jfgonzalez.openbike.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Competicion;

public interface CompeticionRepository extends JpaRepository<Competicion,Long> {

    List<Competicion> findByNombreContainingIgnoreCase(String nombre);

}