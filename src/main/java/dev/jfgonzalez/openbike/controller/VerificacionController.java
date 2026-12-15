package dev.jfgonzalez.openbike.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.jfgonzalez.openbike.service.UsuarioService;
import dev.jfgonzalez.openbike.service.VerificationService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/verificacion")
public class VerificacionController {

    private final VerificationService verificationService;
    private final UsuarioService usuarioService;
    private final boolean googleConfigured;
    private final boolean githubConfigured;

    public VerificacionController(
            VerificationService verificationService,
            UsuarioService usuarioService,
            @Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
            @Value("${GOOGLE_CLIENT_SECRET:}") String googleClientSecret,
            @Value("${GITHUB_CLIENT_ID:}") String githubClientId,
            @Value("${GITHUB_CLIENT_SECRET:}") String githubClientSecret) {
        this.verificationService = verificationService;
        this.usuarioService = usuarioService;
        this.googleConfigured = isConfigured(googleClientId, googleClientSecret);
        this.githubConfigured = isConfigured(githubClientId, githubClientSecret);
    }

    @GetMapping
    public String mostrar(Authentication authentication, Model model, HttpSession session) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/";
        }
        model.addAttribute("emailPendiente", session.getAttribute("emailPendiente"));
        model.addAttribute("usuarioPendiente", session.getAttribute("usuarioPendiente"));
        model.addAttribute("googleConfigured", googleConfigured);
        model.addAttribute("githubConfigured", githubConfigured);
        return "verificacion/form";
    }

    @PostMapping("/iniciar")
    public String iniciar(
            @RequestParam("usuario") String usuario,
            @RequestParam("email") String email,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        String emailLimpio = email == null ? "" : email.trim();

        if (usuarioLimpio.isBlank() || emailLimpio.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Introduce tu nombre de usuario y correo.");
            return "redirect:/verificacion";
        }

        if (!emailLimpio.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            redirectAttributes.addFlashAttribute("error", "Introduce un correo electrónico válido.");
            return "redirect:/verificacion";
        }

        try {
            verificationService.iniciar(usuarioLimpio, emailLimpio);
            session.setAttribute("usuarioPendiente", usuarioLimpio);
            session.setAttribute("emailPendiente", emailLimpio);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Código enviado. Revisa tu correo (también la carpeta de spam).");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/verificacion";
    }

    @PostMapping("/completar")
    public String completar(
            @RequestParam("codigo") String codigo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String email = (String) session.getAttribute("emailPendiente");
        if (email == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Primero solicita un código de verificación.");
            return "redirect:/verificacion";
        }

        VerificationService.Resultado resultado =
                verificationService.verificar(email, codigo == null ? "" : codigo);

        switch (resultado) {
            case OK -> {
                String usuario = (String) session.getAttribute("usuarioPendiente");
                String correoVerificado = email;

                if (usuarioService.registrar(usuario, correoVerificado)) {
                    session.removeAttribute("emailPendiente");
                    session.removeAttribute("usuarioPendiente");
                    session.setAttribute("usuarioVerificado", usuario);
                    redirectAttributes.addFlashAttribute("mensaje",
                            "Registro completado. ¡Bienvenido/a, " + usuario + "!");
                } else {
                    redirectAttributes.addFlashAttribute("error",
                            "El nombre de usuario o el correo ya están registrados.");
                }
            }
            case INCORRECTO -> redirectAttributes.addFlashAttribute("error",
                    "El código no es correcto. Puedes intentarlo de nuevo.");
            case CADUCADO -> {
                session.removeAttribute("emailPendiente");
                session.removeAttribute("usuarioPendiente");
                redirectAttributes.addFlashAttribute("error",
                        "El código ha caducado. Solicita uno nuevo.");
            }
            case BLOQUEADO -> {
                session.removeAttribute("emailPendiente");
                session.removeAttribute("usuarioPendiente");
                redirectAttributes.addFlashAttribute("error",
                        "Demasiados intentos fallidos. Solicita un nuevo código.");
            }
            case NO_EXISTE -> redirectAttributes.addFlashAttribute("error",
                    "No hay ningún código pendiente. Solicita uno nuevo.");
        }

        return "redirect:/verificacion";
    }

    private static boolean isConfigured(String clientId, String clientSecret) {
        return clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }
}