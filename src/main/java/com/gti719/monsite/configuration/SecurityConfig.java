package com.gti719.monsite.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(authorize -> authorize

                    // Pages accessibles sans authentification
                    .requestMatchers(
                            "/",
                            "/css/**",
                            "/images/**",
                            "/error"
                    ).permitAll()

                    // Toutes les autres pages nécessitent
                    // une authentification
                    .anyRequest().authenticated()
            )

            // Active la connexion OAuth 2.0
            .oauth2Login(oauth2 -> oauth2

                    // Après une authentification réussie,
                    // l'utilisateur est envoyé vers /profile
                    .defaultSuccessUrl("/profile", true)
            )

            .sessionManagement(session -> session
                .invalidSessionUrl("/?expired=true")
            )

            // Configuration de la déconnexion locale
            .logout(logout -> logout
                    .logoutSuccessUrl("/")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll()
            );

        return http.build();
    }
}
