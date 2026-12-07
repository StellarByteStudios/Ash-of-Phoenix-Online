package de.stellarbytestudios.aoponline;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Der wichtigste "triviale" Test überhaupt: Schlägt er fehl, lässt sich die Anwendung nicht
 * einmal starten (fehlerhafte Bean-Verdrahtung, ungültige Konfigurationswerte, defekte
 * Flyway-Migration, ...) - und zwar BEVOR das auf dem Raspberry Pi in Produktion auffällt.
 */
@SpringBootTest
@ActiveProfiles("test")
class AopOnlineApplicationTests {

    @Test
    @DisplayName("der Spring-Anwendungskontext startet ohne Fehler")
    void contextLoads() {
        // Bewusst leer: allein das Hochfahren des Kontexts (siehe Klassen-Annotationen) ist der Test.
    }
}
