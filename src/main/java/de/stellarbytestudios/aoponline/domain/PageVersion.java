package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Historischer Schnappschuss eines {@link PageContent}-Standes zu einem Zeitpunkt.
 *
 * <p>Jedes Mal, wenn ein Editor eine Seite speichert, wird VOR dem Überschreiben von
 * {@code PageContent.bodyHtml} der bisherige Stand hier als neue Zeile abgelegt
 * (siehe {@code ChapterEditingService#savePage}). Das ermöglicht - analog zu Wikipedia -
 * eine "Versionsgeschichte"-Ansicht und perspektivisch ein Zurücksetzen auf ältere Stände.</p>
 */
@Entity
@Table(name = "page_version", indexes = {
        @Index(name = "idx_page_version_chapter_locale", columnList = "chapter_id, locale, created_at")
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PageVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(name = "locale", nullable = false, length = 10)
    private String locale;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "body_html", nullable = false, columnDefinition = "TEXT")
    private String bodyHtml;

    @Column(name = "edited_by", nullable = false, length = 100)
    private String editedBy;

    /** Kurzer, optionaler Kommentar des Editors, was/warum geändert wurde (wie ein Commit-Message). */
    @Column(name = "change_comment", length = 300)
    private String changeComment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public PageVersion(Chapter chapter, String locale, String title, String bodyHtml,
                        String editedBy, String changeComment) {
        this.chapter = chapter;
        this.locale = locale;
        this.title = title;
        this.bodyHtml = bodyHtml;
        this.editedBy = editedBy;
        this.changeComment = changeComment;
    }
}
