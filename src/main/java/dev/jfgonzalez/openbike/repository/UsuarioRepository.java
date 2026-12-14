package dev.jfgonzalez.openbike.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario,Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByEmailIgnoreCase(String email);

    long countByActivoTrue();
}
