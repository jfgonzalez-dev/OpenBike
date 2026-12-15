package dev.jfgonzalez.openbike.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import dev.jfgonzalez.openbike.model.Usuario;

@Service
public class OpenBikeOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private static final String USER_ID_ATTRIBUTE = "openbikeUserId";

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final UsuarioService usuarioService;
    private final RestClient githubClient;
    private final Set<String> adminEmails;

    public OpenBikeOAuth2UserService(
            UsuarioService usuarioService,
            @Value("${openbike.security.admin-emails:}") String configuredAdminEmails) {
        this.usuarioService = usuarioService;
        this.githubClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .build();
        this.adminEmails = Stream.of(configuredAdminEmails.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User providerUser = delegate.loadUser(request);
        String provider = request.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = new HashMap<>(providerUser.getAttributes());

        String email;
        if ("github".equals(provider)) {
            email = findVerifiedGithubEmail(request);
        } else {
            email = asString(attributes.get("email"));
            if (!Boolean.TRUE.equals(attributes.get("email_verified"))) {
                throw oauthError("Google no confirmó que el correo electrónico esté verificado.");
            }
        }
        if (email == null || email.isBlank()) {
            throw oauthError("No se pudo obtener un correo del proveedor OAuth.");
        }

        String name = firstNonBlank(
                asString(attributes.get("name")),
                asString(attributes.get("login")),
                email);
        boolean administrator = adminEmails.contains(email.trim().toLowerCase(Locale.ROOT));
        Usuario usuario;
        try {
            usuario = usuarioService.findOrCreateOAuthUser(name, email, administrator);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user"), exception.getMessage(), exception);
        }

        attributes.put(USER_ID_ATTRIBUTE, usuario.getId());
        attributes.put("email", usuario.getEmail());
        attributes.put("name", usuario.getNombre());
        List<GrantedAuthority> authorities = new ArrayList<>(providerUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
        return new DefaultOAuth2User(
                authorities,
                attributes,
                request.getClientRegistration().getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName());
    }

    private String findVerifiedGithubEmail(OAuth2UserRequest request) {
        List<Map<String, Object>> emails = githubClient.get()
                .uri("/user/emails")
                .headers(headers -> headers.setBearerAuth(request.getAccessToken().getTokenValue()))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        if (emails == null) {
            return null;
        }

        return emails.stream()
                .filter(email -> Boolean.TRUE.equals(email.get("verified")))
                .sorted((first, second) -> Boolean.compare(
                        Boolean.TRUE.equals(second.get("primary")),
                        Boolean.TRUE.equals(first.get("primary"))))
                .map(email -> asString(email.get("email")))
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse(null);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    private static String asString(Object value) {
        return value instanceof String text ? text : null;
    }

    private static OAuth2AuthenticationException oauthError(String message) {
        return new OAuth2AuthenticationException(new OAuth2Error("invalid_user_info"), message);
    }
}