package dev.jfgonzalez.openbike.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Localizacion;

public interface LocalizacionRepository extends JpaRepository<Localizacion,Long> {

    List<Localizacion> findByEtapa_IdOrderByOrdenAsc(Long etapaId);

}