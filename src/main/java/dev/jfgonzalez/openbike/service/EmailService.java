package dev.jfgonzalez.openbike.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Encapsula el envío de mensajes mediante la API HTTP de Mailgun.
 * Las credenciales se leen de variables de entorno y no se guardan en el código.
 */
@Service
public class EmailService {

    private final String apiKey;
    private final String domain;
    private final String from;
    private final String apiUrl;

    public EmailService(
            @Value("${MAILGUN_API_KEY:}") String apiKey,
            @Value("${MAILGUN_DOMAIN:}") String domain,
            @Value("${MAILGUN_FROM:postmaster}") String from,
            @Value("${MAILGUN_API_URL:https://api.mailgun.net/v3}") String apiUrl
    ) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.domain = domain == null ? "" : domain.trim();
        this.from = from == null || from.isBlank() ? "postmaster" : from.trim();
        this.apiUrl = apiUrl == null || apiUrl.isBlank() ? "https://api.mailgun.net/v3" : apiUrl.trim();
    }

    public void enviarEmail(String destinatario, String asunto, String texto) {
        if (apiKey.isBlank() || domain.isBlank()) {
            throw new IllegalStateException(
                    "Mailgun no está configurado. Define MAILGUN_API_KEY y MAILGUN_DOMAIN.");
        }

        String remitente = "OpenBike <" + from + "@" + domain + ">";
        String form = "from=" + encode(remitente)
                + "&to=" + encode(destinatario)
                + "&subject=" + encode(asunto)
                + "&text=" + encode(texto);
        String credentials = Base64.getEncoder().encodeToString(
                ("api:" + apiKey).getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl.replaceAll("/$", "") + "/" + domain + "/messages"))
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient().send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String detalle = response.body() == null ? "" : response.body().trim();
                if (detalle.length() > 300) {
                    detalle = detalle.substring(0, 300);
                }

                throw new IllegalStateException(
                        "Mailgun rechazó el envío (HTTP " + response.statusCode() + ")"
                                + (detalle.isEmpty() ? "." : ": " + detalle));
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("No fue posible enviar el email mediante Mailgun.", ex);
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("No fue posible enviar el email mediante Mailgun.", ex);
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
