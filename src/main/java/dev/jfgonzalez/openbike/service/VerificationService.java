package dev.jfgonzalez.openbike.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class VerificationService {

    public enum Resultado { OK, INCORRECTO, CADUCADO, BLOQUEADO, NO_EXISTE }

    private static final Duration EXPIRACION = Duration.ofMinutes(10);
    private static final int MAX_INTENTOS = 5;

    private static class Pendiente {
        final String codigo;
        final Instant expira;
        int intentos = 0;

        Pendiente(String codigo, Instant expira) {
            this.codigo = codigo;
            this.expira = expira;
        }
    }

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Pendiente> pendientes = new ConcurrentHashMap<>();
    private final EmailService emailService;

    public VerificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    public void iniciar(String usuario, String email) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        String emailLimpio = email == null ? "" : email.trim();

        if (usuarioLimpio.isBlank() || emailLimpio.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario y el correo son obligatorios.");
        }

        String codigo = String.format("%06d", random.nextInt(1_000_000));
        String clave = clave(emailLimpio);
        pendientes.put(clave, new Pendiente(codigo, Instant.now().plus(EXPIRACION)));

        try {
            emailService.enviarEmail(
                    emailLimpio,
                    "Tu código de verificación de OpenBike",
                    "Hola " + usuarioLimpio + ",\n\nTu código de verificación es: " + codigo
                            + "\n\nCaduca en 10 minutos. Si no has sido tú, ignora este mensaje.");
        } catch (RuntimeException e) {
            pendientes.remove(clave);
            throw e;
        }
    }

    public Resultado verificar(String email, String codigoIntroducido) {
        String clave = clave(email);
        Pendiente p = pendientes.get(clave);
        if (p == null) return Resultado.NO_EXISTE;

        if (Instant.now().isAfter(p.expira)) {
            pendientes.remove(clave);
            return Resultado.CADUCADO;
        }
        if (p.intentos >= MAX_INTENTOS) {
            pendientes.remove(clave);
            return Resultado.BLOQUEADO;
        }
        p.intentos++;

        if (condigoIntroducido != null && p.codigo.equals(codigoIntroducido.trim())) {
            pendientes.remove(clave);
            return Resultado.OK;
        }
        return Resultado.INCORRECTO;
    }

    private String clave(String email) {
        return email.trim().toLowerCase();
    }
}