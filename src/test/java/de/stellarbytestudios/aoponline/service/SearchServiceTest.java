package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.PageContent;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.repository.PageContentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SearchService – Suche mit Sichtbarkeitsfilterung")
class SearchServiceTest {

    @Mock
    private PageContentRepository pageContentRepository;

    private SearchService service() {
        return new SearchService(pageContentRepository);
    }

    @Test
    @DisplayName("DM-only-Treffer werden für Spieler aus den Suchergebnissen entfernt")
    void dmOnlyHitsAreFilteredOutForPlayers() {
        Chapter playerChapter = new Chapter("verbrennung", null, 0);
        playerChapter.setVisibility(Visibility.PLAYER);
        Chapter dmChapter = new Chapter("drache-azurot", null, 0);
        dmChapter.setVisibility(Visibility.DM_ONLY);

        PageContent playerHit = new PageContent(playerChapter, "de", "Verbrennung", "<p>Feuer...</p>");
        PageContent dmHit = new PageContent(dmChapter, "de", "Azurot der Drache", "<p>Geheime Werte...</p>");

        when(pageContentRepository.searchByTerm("Feuer", "de")).thenReturn(List.of(playerHit, dmHit));

        List<SearchService.SearchHit> playerResults = service().search("Feuer", "de", false);
        List<SearchService.SearchHit> dmResults = service().search("Feuer", "de", true);

        assertThat(playerResults).hasSize(1);
        assertThat(playerResults.get(0).title()).isEqualTo("Verbrennung");
        assertThat(dmResults).hasSize(2);
    }

    @Test
    @DisplayName("ein leerer Suchbegriff liefert sofort eine leere Liste, ohne die Datenbank zu befragen")
    void blankTermReturnsEmptyListWithoutQuerying() {
        List<SearchService.SearchHit> results = service().search("   ", "de", true);

        assertThat(results).isEmpty();
    }
}
