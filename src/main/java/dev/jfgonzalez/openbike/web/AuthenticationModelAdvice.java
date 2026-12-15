package dev.jfgonzalez.openbike.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AuthenticationModelAdvice {

    @ModelAttribute("authenticatedUser")
    public String authenticatedUser(Authentication authentication) {
        if (authentication instanceof OAuth2AuthenticationToken) {
            if (authentication.getPrincipal() instanceof OAuth2User user) {
                String email = user.getAttribute("email");
                if (email != null && !email.isBlank()) {
                    return email;
                }
            }
            return authentication.getName();
        }
        return null;
    }
}