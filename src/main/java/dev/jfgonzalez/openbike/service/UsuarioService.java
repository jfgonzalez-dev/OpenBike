package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.Usuario;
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
        usuarioRepository.save(usuario);
        return true;
    }
}
