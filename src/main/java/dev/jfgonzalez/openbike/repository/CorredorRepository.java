package dev.jfgonzalez.openbike.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Corredor;

public interface CorredorRepository extends JpaRepository<Corredor,Long> {

    List<Corredor> findByNombreContainingIgnoreCase(String nombre);

}