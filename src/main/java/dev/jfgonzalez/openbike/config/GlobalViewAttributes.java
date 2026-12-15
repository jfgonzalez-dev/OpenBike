package dev.jfgonzalez.openbike.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.model.UsuarioRolEnum;
import dev.jfgonzalez.openbike.service.UsuarioService;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalViewAttributes {

    private final UsuarioService usuarioService;

    public GlobalViewAttributes(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute
    public void addGlobalAttributes(Model model, HttpSession session) {
        String email = resolveAuthenticatedEmail(session);
        boolean isAdmin = false;

        if (email != null && !email.isBlank()) {
            Usuario usuario = usuarioService.findByEmail(email.trim());
            if (usuario != null) {
                isAdmin = usuario.isActivo() && usuario.getRol() == UsuarioRolEnum.ADMIN;
            }
        }

        model.addAttribute("isAdmin", isAdmin);
    }

    private String resolveAuthenticatedEmail(HttpSession session) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            Object principal = auth.getPrincipal();
            if (principal instanceof OAuth2User oauth2User) {
                Object emailAttr = oauth2User.getAttribute("email");
                if (emailAttr instanceof String email && !email.isBlank()) {
                    return email;
                }
            }
            if (auth.getName() != null && auth.getName().contains("@")) {
                return auth.getName();
            }
        }

        Object sessionUser = session.getAttribute("authenticatedUser");
        if (sessionUser instanceof String email && !email.isBlank()) {
            return email;
        }
        return null;
    }
}