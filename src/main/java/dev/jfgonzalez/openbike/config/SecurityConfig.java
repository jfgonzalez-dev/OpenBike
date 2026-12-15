package dev.jfgonzalez.openbike.config;

import dev.jfgonzalez.openbike.service.OpenBikeOAuth2UserService;
import dev.jfgonzalez.openbike.web.OAuth2LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            OpenBikeOAuth2UserService oAuth2UserService,
            OAuth2LoginSuccessHandler successHandler) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(
                                "/", "/login", "/verificacion/**", "/oauth2/**", "/login/oauth2/**",
                                "/css/**", "/js/**", "/images/**")
                        .permitAll()
                        .anyRequest().permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(oAuth2UserService))
                        .successHandler(successHandler)
                        .failureUrl("/login?error"))
                .logout(logout -> logout.logoutSuccessUrl("/"));

        return http.build();
    }
}