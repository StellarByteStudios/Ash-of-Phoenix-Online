package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.PageContent;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.repository.PageContentRepository;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Durchsucht Titel und Fließtext aller Seiten nach einem Suchbegriff (z.B. "Feuerball"
 * -> Treffer auf der Zauber-Seite). Ergebnisse werden - analog zur Navigation - nach dem
 * aktuellen Ansichtsmodus gefiltert, damit Spieler über die Suche keine DM-only Inhalte
 * finden können, die in der Navigation ja ebenfalls ausgeblendet sind.
 */
@Service
@RequiredArgsConstructor
public class SearchService {

    public record SearchHit(String title, String slugPath, String snippet) {}

    private final PageContentRepository pageContentRepository;

    @Transactional(readOnly = true)
    public List<SearchHit> search(String term, String locale, boolean showDmContent) {
        if (term == null || term.isBlank()) {
            return List.of();
        }
        return pageContentRepository.searchByTerm(term.trim(), locale).stream()
                .filter(pc -> showDmContent || pc.getChapter().getVisibility() == Visibility.PLAYER)
                .map(this::toHit)
                .toList();
    }

    private SearchHit toHit(PageContent content) {
        String plainText = Jsoup.parse(content.getBodyHtml()).text();
        String snippet = plainText.length() > 180 ? plainText.substring(0, 180) + "…" : plainText;
        return new SearchHit(content.getTitle(), content.getChapter().getSlugPath(), snippet);
    }
}
