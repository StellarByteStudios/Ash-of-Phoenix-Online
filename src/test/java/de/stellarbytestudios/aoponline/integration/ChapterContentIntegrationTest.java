package de.stellarbytestudios.aoponline.integration;

import de.stellarbytestudios.aoponline.dto.PageView;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import de.stellarbytestudios.aoponline.service.ChapterContentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prüft gegen eine ECHTE (über Testcontainers gestartete) PostgreSQL-Datenbank, dass
 * (a) alle Flyway-Migrationen (V1-V3) fehlerfrei durchlaufen und
 * (b) das darauf aufbauende Seed-Navigationsgerüst über den vollen Software-Stack
 *     (Repository -> Service -> DTO) korrekt auslesbar ist.
 */
@DisplayName("Ende-zu-Ende gegen echtes PostgreSQL: Flyway-Migrationen + Seed-Navigation")
class ChapterContentIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private ChapterContentService chapterContentService;

    @Test
    @DisplayName("die per Flyway geseedete Navigationsstruktur ist über alle Schichten hinweg lesbar")
    void seededNavigationTreeIsReadableThroughFullStack() {
        assertThat(chapterRepository.findBySlugPath("klassen/krieger/kaempfer")).isPresent();
        assertThat(chapterRepository.findBySlugPath("rassen/elfen/mondelfen")).isPresent();

        PageView burnPage = chapterContentService.loadForDisplay(
                "grundmechaniken/zusatzeffekte/verbrennung", "de", false
        );

        assertThat(burnPage.title()).isEqualTo("Verbrennung");
        // Der in V2 hinterlegte Tag-Kurzcode [[tag:BURN]] muss vom InlineTagResolverService
        // bereits zu einem echten Link mit Icon aufgelöst worden sein.
        assertThat(burnPage.bodyHtml()).contains("flame.svg").doesNotContain("[[tag:BURN]]");
    }

    @Test
    @DisplayName("ein als DM_ONLY markiertes Kapitel ist für Spieler über den vollen Stack nicht erreichbar")
    void dmOnlyChapterIsUnreachableForPlayers() {
        assertThat(chapterRepository.findBySlugPath("npcs")).isPresent();

        org.junit.jupiter.api.Assertions.assertThrows(
                java.util.NoSuchElementException.class,
                () -> chapterContentService.loadForDisplay("npcs", "de", false)
        );

        // Im DM-Modus (dmContext = true) ist dieselbe Seite jedoch problemlos erreichbar.
        PageView npcPage = chapterContentService.loadForDisplay("npcs", "de", true);
        assertThat(npcPage).isNotNull();
    }
}
