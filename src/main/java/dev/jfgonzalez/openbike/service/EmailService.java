package dev.jfgonzalez.openbike.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;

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
            @Value("${mailgun.api-key:}") String apiKey,
            @Value("${mailgun.domain:}") String domain,
            @Value("${mailgun.from:}") String from,
            @Value("${mailgun.api-url:https://api.mailgun.net/v3}") String apiUrl) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.domain = domain == null ? "" : domain.trim();
        this.from = from == null ? "" : from.trim();
        this.apiUrl = apiUrl == null ? "https://api.mailgun.net/v3" : apiUrl.trim();
    }

    public void enviarEmail(String destinatario, String asunto, String texto) {
        if (apiKey.isBlank() || domain.isBlank()) {
            throw new IllegalStateException(
                    "Mailgun no está configurado. Define MAILGUN_API_KEY y MAILGUN_DOMAIN.");
        }

        String remitente = from.isBlank() ? "OpenBike <postmaster@" + domain + ">" : from;

        HttpResponse<JsonNode> response = Unirest
                .post(apiUrl.replaceAll("/$", "") + "/" + domain + "/messages")
                .basicAuth("api", apiKey)
                .queryString("from", remitente)
                .queryString("to", destinatario)
                .queryString("subject", asunto)
                .queryString("text", texto)
                .asJson();

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            throw new IllegalStateException(
                    "Mailgun rechazó el envío (HTTP " + response.getStatus() + ").");
        }
    }
}
