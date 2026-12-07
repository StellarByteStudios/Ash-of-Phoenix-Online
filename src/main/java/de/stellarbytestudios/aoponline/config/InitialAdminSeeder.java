package de.stellarbytestudios.aoponline.config;

import de.stellarbytestudios.aoponline.domain.EditorAccount;
import de.stellarbytestudios.aoponline.repository.EditorAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Legt EINMALIG (nur falls noch gar kein Editor-Konto existiert) einen ersten Administrator an.
 *
 * <p><b>Warum kein fest hinterlegtes Passwort in einer SQL-Seed-Datei?</b>
 * Ein in Flyway-Migrationen eingecheckter Passwort-Hash landet im Git-Repository und somit
 * potenziell öffentlich einsehbar (z.B. im GitHub-Repo dieses Projekts). Stattdessen werden
 * Benutzername und Passwort für den ALLERERSTEN Start ausschließlich über Umgebungsvariablen
 * ({@code AOP_ADMIN_USERNAME}, {@code AOP_ADMIN_PASSWORD}) übergeben, z.B. in der
 * docker-compose.yml NUR lokal auf dem Raspberry Pi, nicht im Repository. Nach dem ersten Login
 * sollte das Passwort umgehend geändert werden (Passwort-Änderung ist Teil eines Folge-Milestones).</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InitialAdminSeeder implements CommandLineRunner {

    private final EditorAccountRepository editorAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${aop.admin.bootstrap-username:}")
    private String bootstrapUsername;

    @Value("${aop.admin.bootstrap-password:}")
    private String bootstrapPassword;

    @Override
    public void run(String... args) {
        if (editorAccountRepository.count() > 0) {
            return; // Es existiert bereits mindestens ein Konto -> nichts zu tun.
        }
        if (bootstrapUsername.isBlank() || bootstrapPassword.isBlank()) {
            log.warn("Kein Editor-Konto vorhanden und AOP_ADMIN_USERNAME/AOP_ADMIN_PASSWORD nicht "
                    + "gesetzt - es kann sich aktuell niemand als Editor anmelden!");
            return;
        }
        editorAccountRepository.save(new EditorAccount(
                bootstrapUsername, passwordEncoder.encode(bootstrapPassword), EditorAccount.Role.ADMIN
        ));
        log.info("Initiales Admin-Konto '{}' angelegt. Bitte Passwort nach dem ersten Login ändern.",
                bootstrapUsername);
    }
}
