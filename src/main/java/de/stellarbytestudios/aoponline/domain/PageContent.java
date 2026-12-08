package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Der tatsächliche, anzeigbare Inhalt EINES Kapitels in EINER Sprache.
 *
 * <p>Pro {@link Chapter} kann es mehrere PageContent-Zeilen geben - eine je unterstützter
 * {@code locale} (z.B. "de", später "en"). Das erfüllt die Anforderung, die Seite später
 * übersetzbar zu machen, ohne dass dafür JETZT schon andere Sprachtexte existieren müssen:
 * Ist für eine angeforderte Sprache keine Zeile vorhanden, fällt {@code ChapterContentService}
 * automatisch auf "de" zurück (siehe docs/ARCHITECTURE.md, Abschnitt "Mehrsprachigkeit").</p>
 *
 * <p>Der historische Verlauf der Bearbeitungen liegt NICHT hier, sondern in {@link PageVersion} -
 * PageContent speichert immer nur den aktuell gültigen ("HEAD") Stand, damit Lesezugriffe
 * (die weitaus häufiger sind als Bearbeitungen) ohne Join auf eine Versionstabelle auskommen.</p>
 */
@Entity
@Table(name = "page_content", uniqueConstraints = {
        @UniqueConstraint(name = "uq_page_content_chapter_locale", columnNames = {"chapter_id", "locale"})
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PageContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    /** BCP-47-ähnliches Sprachkürzel, z.B. "de", "en". */
    @Column(name = "locale", nullable = false, length = 10)
    private String locale;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    /**
     * Bereits serverseitig sanitiztes HTML (siehe {@code RichTextSanitizationService}).
     * Wird im Thymeleaf-Template bewusst mit th:utext (ungeschützt) ausgegeben - das ist hier
     * sicher, WEIL die Sanitization beim Speichern erzwungen wird, nicht erst beim Anzeigen.
     */
    @Column(name = "body_html", nullable = false, columnDefinition = "TEXT")
    private String bodyHtml;

    /**
     * Kurzfassung/Teaser für Suchergebnisse und Verlinkungs-Vorschau (Tooltip),
     * automatisch aus bodyHtml generiert, kann aber von Editoren überschrieben werden.
     */
    @Column(name = "summary", length = 500)
    private String summary;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    public PageContent(Chapter chapter, String locale, String title, String bodyHtml) {
        this.chapter = chapter;
        this.locale = locale;
        this.title = title;
        this.bodyHtml = bodyHtml;
    }
}
