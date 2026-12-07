package de.stellarbytestudios.aoponline.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Sicherheits-Konfiguration.
 *
 * <p><b>Grundprinzip (siehe docs/ARCHITECTURE.md, Abschnitt "Sicherheit"):</b>
 * Das Lesen des Regelwerks ist IMMER öffentlich (auch ohne Login) - schließlich soll die
 * gesamte Spielgruppe ohne Benutzerkonten darauf zugreifen können. Geschützt sind
 * ausschließlich die schreibenden Pfade unter {@code /editor/**}. Der "DM-Ansichtsmodus"
 * (siehe {@code ViewModeController}) ist bewusst KEIN Teil von Spring Security, da er keine
 * echte Authentifizierung, sondern nur eine geteilte Kennung für die Spielleitung darstellt.</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt: adaptives, salted Hash-Verfahren - Passwörter werden NIE im Klartext gespeichert.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Statische Assets (CSS/JS/Icons) und alle Lese-Pfade sind frei zugänglich.
                        .requestMatchers("/", "/wiki/**", "/suche", "/suche/**", "/css/**", "/js/**",
                                "/images/**", "/uploads/**", "/webjars/**", "/login", "/api/suche").permitAll()
                        // Umschalten der Spieler-/DM-Ansicht erfordert keinen Editor-Account.
                        .requestMatchers("/ansicht/**").permitAll()
                        // Alles unterhalb von /editor/** erfordert eine eingeloggte Person mit
                        // mindestens der Rolle EDITOR (siehe EditorAccount.Role).
                        .requestMatchers("/editor/**").hasAnyRole("EDITOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/"))
                // Kein rein zustandsloses API -> klassische, serverseitig verwaltete HTTP-Session
                // passt am besten zum serverseitig gerenderten Thymeleaf-Frontend.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

        return http.build();
    }
}
