package de.stellarbytestudios.aoponline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Einstiegspunkt von "Ash of Phoenix Online" (AoP-Online).
 *
 * <p>Siehe {@code docs/ARCHITECTURE.md} für die vollständige Architekturbeschreibung und
 * die Begründung aller wesentlichen technischen Entscheidungen.</p>
 */
@SpringBootApplication
public class AopOnlineApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopOnlineApplication.class, args);
    }
}
