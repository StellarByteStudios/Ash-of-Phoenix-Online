package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.PageContent;
import de.stellarbytestudios.aoponline.domain.PageVersion;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import de.stellarbytestudios.aoponline.repository.PageContentRepository;
import de.stellarbytestudios.aoponline.repository.PageVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/**
 * Kapselt alle schreibenden Operationen auf dem Regelwerk (nur für authentifizierte Editoren
 * erreichbar - die eigentliche Zugriffskontrolle sitzt in {@code SecurityConfig} /
 * {@code @PreAuthorize} auf dem aufrufenden Controller, NICHT hier noch einmal dupliziert).
 */
@Service
@RequiredArgsConstructor
public class ChapterEditingService {

    private final ChapterRepository chapterRepository;
    private final PageContentRepository pageContentRepository;
    private final PageVersionRepository pageVersionRepository;
    private final RichTextSanitizationService sanitizationService;

    /**
     * Speichert eine Bearbeitung. Legt VOR dem Überschreiben automatisch einen
     * {@link PageVersion}-Schnappschuss des bisherigen Standes an (Wikipedia-artige Historie).
     */
    @Transactional
    public void savePageContent(String slugPath, String locale, String newTitle,
                                 String rawHtmlFromEditor, String editorUsername, String changeComment) {
        Chapter chapter = chapterRepository.findBySlugPath(slugPath)
                .orElseThrow(() -> new NoSuchElementException("Kapitel nicht gefunden: " + slugPath));

        String cleanHtml = sanitizationService.sanitize(rawHtmlFromEditor);

        PageContent existing = pageContentRepository.findByChapter_IdAndLocale(chapter.getId(), locale).orElse(null);

        if (existing != null) {
            // Alten Stand als Versionshistorie sichern, bevor er überschrieben wird.
            pageVersionRepository.save(new PageVersion(
                    chapter, locale, existing.getTitle(), existing.getBodyHtml(), editorUsername, changeComment
            ));
            existing.setTitle(newTitle);
            existing.setBodyHtml(cleanHtml);
            existing.setUpdatedBy(editorUsername);
            existing.setUpdatedAt(java.time.Instant.now());
        } else {
            pageContentRepository.save(new PageContent(chapter, locale, newTitle, cleanHtml));
        }
    }

    /**
     * Legt ein neues (Unter-)Kapitel an. {@code parentSlugPath} darf {@code null} sein,
     * dann entsteht ein neuer Wurzelknoten (z.B. ein komplett neues Hauptkapitel).
     */
    @Transactional
    public Chapter createChapter(String parentSlugPath, String slug, String title,
                                  Visibility visibility, String editorUsername) {
        Chapter parent = parentSlugPath == null ? null : chapterRepository.findBySlugPath(parentSlugPath)
                .orElseThrow(() -> new NoSuchElementException("Übergeordnetes Kapitel nicht gefunden: " + parentSlugPath));

        int siblingCount = parent == null
                ? chapterRepository.findByParentIsNullOrderByOrderIndexAsc().size()
                : chapterRepository.findByParent_IdOrderByOrderIndexAsc(parent.getId()).size();

        Chapter chapter = new Chapter(slug, parent, siblingCount);
        chapter.setVisibility(visibility);
        chapter.recalculateSlugPath();
        chapter = chapterRepository.save(chapter);

        pageContentRepository.save(new PageContent(
                chapter, ChapterContentService.DEFAULT_LOCALE, title,
                "<p><em>Noch kein Inhalt - bitte bearbeiten.</em></p>"
        ));

        return chapter;
    }
}
