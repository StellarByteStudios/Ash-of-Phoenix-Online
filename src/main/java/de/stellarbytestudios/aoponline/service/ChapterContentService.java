package de.stellarbytestudios.aoponline.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.DataTable;
import de.stellarbytestudios.aoponline.domain.PageContent;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.dto.PageView;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import de.stellarbytestudios.aoponline.repository.DataTableRepository;
import de.stellarbytestudios.aoponline.repository.PageContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Zentraler Service, um EINE Kapitelseite zum Anzeigen aufzubereiten:
 * <ol>
 *   <li>Kapitel über den vollständigen Slug-Pfad auflösen</li>
 *   <li>Inhalt in der gewünschten Sprache laden, mit Fallback auf Deutsch ({@code DEFAULT_LOCALE})</li>
 *   <li>Inline-Tag-Kurzcodes auflösen (Icons/Querverweise)</li>
 *   <li>Zugehörige strukturierte Tabellen laden und in Anzeige-DTOs umwandeln</li>
 *   <li>Breadcrumb-Pfad (Kapitel -> Unterkapitel -> ... ) aufbauen</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class ChapterContentService {

    public static final String DEFAULT_LOCALE = "de";

    private final ChapterRepository chapterRepository;
    private final PageContentRepository pageContentRepository;
    private final DataTableRepository dataTableRepository;
    private final InlineTagResolverService inlineTagResolverService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(readOnly = true)
    public PageView loadForDisplay(String slugPath, String requestedLocale, boolean dmContext) {
        Chapter chapter = chapterRepository.findBySlugPath(slugPath)
                .orElseThrow(() -> new NoSuchElementException("Kein Kapitel mit Pfad '" + slugPath + "' gefunden"));

        if (chapter.getVisibility() == Visibility.DM_ONLY && !dmContext) {
            // Wird vom Controller als 404 (nicht 403!) behandelt, damit Spieler nicht einmal
            // erfahren, DASS es diese Seite überhaupt gibt (siehe docs/ARCHITECTURE.md).
            throw new NoSuchElementException("Kapitel ist nur im DM-Modus sichtbar");
        }

        PageContent content = pageContentRepository.findByChapter_IdAndLocale(chapter.getId(), requestedLocale)
                .orElse(null);
        boolean usedFallback = false;
        if (content == null && !DEFAULT_LOCALE.equals(requestedLocale)) {
            content = pageContentRepository.findByChapter_IdAndLocale(chapter.getId(), DEFAULT_LOCALE).orElse(null);
            usedFallback = true;
        }
        if (content == null) {
            throw new NoSuchElementException("Für Kapitel '" + slugPath + "' existiert noch kein Inhalt");
        }

        String resolvedHtml = inlineTagResolverService.resolve(content.getBodyHtml());

        List<PageView.DataTableView> tables = dataTableRepository.findByChapter_IdOrderByOrderIndexAsc(chapter.getId())
                .stream().map(this::toTableView).toList();

        return new PageView(
                content.getTitle(),
                chapter.getSlugPath(),
                resolvedHtml,
                chapter.getVisibility() == Visibility.DM_ONLY,
                usedFallback,
                tables,
                buildBreadcrumbs(chapter)
        );
    }

    @SneakyThrows
    private PageView.DataTableView toTableView(DataTable table) {
        List<PageView.ColumnView> columns = objectMapper.readValue(
                table.getColumnsJson(), objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
        ).stream().map(raw -> {
            @SuppressWarnings("unchecked") Map<String, Object> m = (Map<String, Object>) raw;
            return new PageView.ColumnView(
                    (String) m.get("key"),
                    (String) m.get("label"),
                    Boolean.TRUE.equals(m.get("filterable")),
                    Boolean.TRUE.equals(m.get("sortable"))
            );
        }).toList();

        List<Map<String, String>> rows = objectMapper.readValue(
                table.getRowsJson(), objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
        );

        return new PageView.DataTableView(table.getCaption(), columns, rows);
    }

    private List<PageView.BreadcrumbItem> buildBreadcrumbs(Chapter chapter) {
        List<PageView.BreadcrumbItem> breadcrumbs = new ArrayList<>();
        Chapter cursor = chapter;
        while (cursor != null) {
            breadcrumbs.add(0, new PageView.BreadcrumbItem(cursor.getSlug(), cursor.getSlugPath()));
            cursor = cursor.getParent();
        }
        return breadcrumbs;
    }
}
