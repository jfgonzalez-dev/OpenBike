package dev.jfgonzalez.openbike.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.model.UsuarioRolEnum;
import dev.jfgonzalez.openbike.repository.UsuarioRepository;

@Service
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> getAll() {
        return usuarioRepository.findAll();
    }

    public long getUsuariosActivosCount() {
        return usuarioRepository.countByActivoTrue();
    }

    public Usuario findById(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public Usuario findByEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email).orElse(null);
    }

    @Transactional
    public Usuario findOrCreateOAuthUser(String nombre, String email, boolean administrador) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String emailLimpio = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (nombreLimpio.isBlank() || emailLimpio.isBlank()) {
            throw new IllegalArgumentException("El proveedor no devolvió nombre y correo válidos.");
        }

        Optional<Usuario> existente = usuarioRepository.findByEmailIgnoreCase(emailLimpio);
        Usuario usuario = existente.orElseGet(() -> {
            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombreLimpio);
            nuevo.setEmail(emailLimpio);
            nuevo.setRol(UsuarioRolEnum.USER);
            nuevo.setActivo(true);
            return nuevo;
        });

        if (!usuario.isActivo()) {
            throw new IllegalStateException("La cuenta está desactivada. Contacta con un administrador.");
        }
        if (existente.isEmpty() || administrador) {
            usuario.setNombre(nombreLimpio);
            if (administrador) {
                usuario.setRol(UsuarioRolEnum.ADMIN);
            }
            usuario = usuarioRepository.save(usuario);
        }
        return usuario;
    }

    public boolean registrar(String nombre, String email) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String emailLimpio = email == null ? "" : email.trim();

        if (nombreLimpio.isBlank() || emailLimpio.isBlank()) {
            return false;
        }
        if (usuarioRepository.existsByNombreIgnoreCase(nombreLimpio)
                || usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            return false;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombreLimpio);
        usuario.setEmail(emailLimpio);
        usuario.setRol(UsuarioRolEnum.USER);
        usuarioRepository.save(usuario);
        return true;
    }
}
