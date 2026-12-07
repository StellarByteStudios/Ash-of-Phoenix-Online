package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.dto.NavigationNode;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Reiner Unit-Test (keine Spring-/Datenbank-Infrastruktur, siehe @ExtendWith(MockitoExtension))
 * für die fachlich wichtigste Regel in {@link NavigationService}:
 * DM-only-Kapitel (und ihre gesamten Unterbäume) dürfen in der Spieler-Ansicht NICHT auftauchen.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NavigationService – Sichtbarkeitsfilterung des Kapitelbaums")
class NavigationServiceTest {

    @Mock
    private ChapterRepository chapterRepository;

    private NavigationService navigationService() {
        return new NavigationService(chapterRepository);
    }

    @Nested
    @DisplayName("wenn ein Wurzelkapitel DM_ONLY ist")
    class DmOnlyRootChapter {

        @Test
        @DisplayName("wird es in der Spieler-Ansicht komplett ausgeblendet")
        void hiddenInPlayerView() {
            Chapter npcChapter = buildChapter("npcs", "npcs", Visibility.DM_ONLY, null, 0);
            when(chapterRepository.findByParentIsNullOrderByOrderIndexAsc()).thenReturn(List.of(npcChapter));

            List<NavigationNode> tree = navigationService().buildVisibleTree(false, null);

            assertThat(tree).isEmpty();
        }

        @Test
        @DisplayName("ist es in der Spielleiter-Ansicht sichtbar")
        void visibleInDmView() {
            Chapter npcChapter = buildChapter("npcs", "npcs", Visibility.DM_ONLY, null, 0);
            when(chapterRepository.findByParentIsNullOrderByOrderIndexAsc()).thenReturn(List.of(npcChapter));

            List<NavigationNode> tree = navigationService().buildVisibleTree(true, null);

            assertThat(tree).hasSize(1);
            assertThat(tree.get(0).dmOnly()).isTrue();
        }
    }

    @Test
    @DisplayName("ein DM_ONLY-Unterkapitel wird aus einem ansonsten sichtbaren Elternkapitel entfernt")
    void dmOnlyChildIsFilteredOutOfVisibleParent() throws Exception {
        Chapter parent = buildChapter("gegenstaende", "gegenstaende", Visibility.PLAYER, null, 0);
        Chapter visibleChild = buildChapter("waffen", "gegenstaende/waffen", Visibility.PLAYER, parent, 0);
        Chapter dmOnlyChild = buildChapter("fallen", "gegenstaende/fallen", Visibility.DM_ONLY, parent, 1);
        setChildren(parent, List.of(visibleChild, dmOnlyChild));

        when(chapterRepository.findByParentIsNullOrderByOrderIndexAsc()).thenReturn(List.of(parent));

        List<NavigationNode> tree = navigationService().buildVisibleTree(false, null);

        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).children()).hasSize(1);
        assertThat(tree.get(0).children().get(0).slugPath()).isEqualTo("gegenstaende/waffen");
    }

    @Test
    @DisplayName("der aktuell angezeigte Pfad wird im Baum als 'currentPage' markiert")
    void marksCurrentPage() {
        Chapter chapter = buildChapter("attribute", "attribute", Visibility.PLAYER, null, 0);
        when(chapterRepository.findByParentIsNullOrderByOrderIndexAsc()).thenReturn(List.of(chapter));

        List<NavigationNode> tree = navigationService().buildVisibleTree(false, "attribute");

        assertThat(tree.get(0).currentPage()).isTrue();
    }

    // ------------------------------------------------------------------------------------------
    // Hilfsmethoden: Chapter hat absichtlich einen geschützten No-Args-Konstruktor (siehe
    // Entity-Javadoc), daher wird hier per Reflection ein Test-Objekt zusammengebaut, statt
    // Lombok-generierte Setter für reine Test-Zwecke "unsauber" public zu machen.
    // ------------------------------------------------------------------------------------------
    private Chapter buildChapter(String slug, String slugPath, Visibility visibility, Chapter parent, int order) {
        Chapter chapter = new Chapter(slug, parent, order);
        chapter.setVisibility(visibility);
        chapter.recalculateSlugPath();
        // recalculateSlugPath() berechnet aus slug+parent - für Testfälle mit abweichendem
        // slugPath (z.B. "gegenstaende/waffen") wird der Wert hier bewusst überschrieben.
        setField(chapter, "slugPath", slugPath);
        return chapter;
    }

    private void setChildren(Chapter parent, List<Chapter> children) {
        setField(parent, "children", children);
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = Chapter.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
