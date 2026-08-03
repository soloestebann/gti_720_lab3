package com.gti719.idperso.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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
                                "/register",
                                "/login",
                                "/oauth2/token",
                                "/api/userinfo",
                                "/css/**",
                                "/error"
                        ).permitAll()
                        // Toutes les autres pages nécessitent
                        // une authentification
                        .anyRequest().authenticated()
                )
                // Utilise la page de connexion créée pour IDPERSO
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        .permitAll()
                )
                .csrf(csrf -> csrf
                        // MONSITE envoie cette requête serveur à serveur
                        .ignoringRequestMatchers("/oauth2/token")
                )
                // Configuration de la déconnexion locale
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
