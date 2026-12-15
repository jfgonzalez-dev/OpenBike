package dev.jfgonzalez.openbike.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.service.UsuarioService;
import dev.jfgonzalez.openbike.service.VerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private static final String SESSION_LOGIN_EMAIL = "loginEmailPendiente";

    private final boolean googleConfigured;
    private final boolean githubConfigured;
    private final UsuarioService usuarioService;
    private final VerificationService verificationService;
    private final SecurityContextRepository securityContextRepository;

    public LoginController(
            @Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
            @Value("${GOOGLE_CLIENT_SECRET:}") String googleClientSecret,
            @Value("${GITHUB_CLIENT_ID:}") String githubClientId,
            @Value("${GITHUB_CLIENT_SECRET:}") String githubClientSecret,
            UsuarioService usuarioService,
            VerificationService verificationService,
            SecurityContextRepository securityContextRepository) {
        this.googleConfigured = isConfigured(googleClientId, googleClientSecret);
        this.githubConfigured = isConfigured(githubClientId, githubClientSecret);
        this.usuarioService = usuarioService;
        this.verificationService = verificationService;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/login")
    public String login(Authentication authentication, HttpSession session, Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/";
        }
        Object pendingEmail = session.getAttribute(SESSION_LOGIN_EMAIL);
        if (pendingEmail instanceof String email && !email.isBlank()) {
            model.addAttribute("loginEmailPendiente", email);
        }
        model.addAttribute("googleConfigured", googleConfigured);
        model.addAttribute("githubConfigured", githubConfigured);
        return "login";
    }

    @PostMapping("/login/codigo/enviar")
    public String enviarCodigoLogin(
            @RequestParam("email") String email,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String emailLimpio = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (emailLimpio.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Introduce un correo electrónico válido.");
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.findByEmail(emailLimpio);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("error",
                    "No existe una cuenta registrada con ese correo. Regístrate primero.");
            return "redirect:/login";
        }
        if (!usuario.isActivo()) {
            redirectAttributes.addFlashAttribute("error",
                    "Esta cuenta está desactivada. Contacta con un administrador.");
            return "redirect:/login";
        }

        try {
            verificationService.iniciar(usuario.getNombre(), usuario.getEmail());
            session.setAttribute(SESSION_LOGIN_EMAIL, usuario.getEmail());
            redirectAttributes.addFlashAttribute("mensaje",
                    "Te hemos enviado un código de 6 dígitos a " + usuario.getEmail() + ".");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error",
                    "No se pudo enviar el código de acceso. Revisa la configuración de correo.");
        }
        return "redirect:/login";
    }

    @PostMapping("/login/codigo/verificar")
    public String verificarCodigoLogin(
            @RequestParam(name = "email", required = false) String email,
            @RequestParam("codigo") String codigo,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String targetEmail = (email != null && !email.isBlank())
                ? email.trim().toLowerCase(Locale.ROOT)
                : String.valueOf(session.getAttribute(SESSION_LOGIN_EMAIL)).trim().toLowerCase(Locale.ROOT);

        if (targetEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Solicita primero un código de acceso.");
            return "redirect:/login";
        }

        VerificationService.Resultado resultado = verificationService.verificar(targetEmail, codigo);
        if (resultado != VerificationService.Resultado.OK) {
            String msg = switch (resultado) {
                case CADUCADO -> "El código ha caducado. Solicita uno nuevo.";
                case BLOQUEADO -> "Se superó el número máximo de intentos. Solicita un nuevo código.";
                case NO_EXISTE -> "No hay una solicitud de código activa para este correo.";
                default -> "Código incorrecto. Inténtalo de nuevo.";
            };
            session.setAttribute(SESSION_LOGIN_EMAIL, targetEmail);
            redirectAttributes.addFlashAttribute("error", msg);
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.findByEmail(targetEmail);
        if (usuario == null || !usuario.isActivo()) {
            session.removeAttribute(SESSION_LOGIN_EMAIL);
            redirectAttributes.addFlashAttribute("error", "La cuenta no está disponible para iniciar sesión.");
            return "redirect:/login";
        }

        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(usuario.getEmail(), null, authorities);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authToken);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        session.removeAttribute(SESSION_LOGIN_EMAIL);
        session.setAttribute("authenticatedUser", usuario.getEmail());

        return "redirect:/";
    }

    @PostMapping("/login/codigo/cancelar")
    public String cancelarCodigoLogin(HttpSession session) {
        session.removeAttribute(SESSION_LOGIN_EMAIL);
        return "redirect:/login";
    }

    private static boolean isConfigured(String clientId, String clientSecret) {
        return clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }
}