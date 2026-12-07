package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.PageContent;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import de.stellarbytestudios.aoponline.repository.PageContentRepository;
import de.stellarbytestudios.aoponline.repository.PageVersionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChapterEditingService – Speichern von Bearbeitungen und Anlegen neuer Kapitel")
class ChapterEditingServiceTest {

    @Mock private ChapterRepository chapterRepository;
    @Mock private PageContentRepository pageContentRepository;
    @Mock private PageVersionRepository pageVersionRepository;

    private ChapterEditingService service;

    @BeforeEach
    void setUp() {
        // Der echte Sanitizer wird bewusst NICHT gemockt - Jsoup-Aufrufe sind schnell und
        // deterministisch, ein Mock würde hier nur unnötige Komplexität hinzufügen.
        service = new ChapterEditingService(
                chapterRepository, pageContentRepository, pageVersionRepository,
                new RichTextSanitizationService()
        );
    }

    @Test
    @DisplayName("beim Überschreiben eines bestehenden Inhalts wird zuerst der alte Stand als PageVersion gesichert")
    void savingExistingContentCreatesVersionSnapshotFirst() {
        Chapter chapter = new Chapter("verbrennung", null, 0);
        chapter.recalculateSlugPath();
        when(chapterRepository.findBySlugPath("grundmechaniken/zusatzeffekte/verbrennung"))
                .thenReturn(Optional.of(chapter));

        PageContent existing = new PageContent(chapter, "de", "Alter Titel", "<p>Alter Inhalt</p>");
        when(pageContentRepository.findByChapter_IdAndLocale(any(), eq("de"))).thenReturn(Optional.of(existing));

        service.savePageContent(
                "grundmechaniken/zusatzeffekte/verbrennung", "de",
                "Neuer Titel", "<p>Neuer Inhalt</p><script>böse</script>",
                "max.mustermann", "Tippfehler korrigiert"
        );

        ArgumentCaptor<de.stellarbytestudios.aoponline.domain.PageVersion> versionCaptor =
                ArgumentCaptor.forClass(de.stellarbytestudios.aoponline.domain.PageVersion.class);
        verify(pageVersionRepository).save(versionCaptor.capture());

        assertThat(versionCaptor.getValue().getTitle()).isEqualTo("Alter Titel");
        assertThat(versionCaptor.getValue().getBodyHtml()).isEqualTo("<p>Alter Inhalt</p>");
        assertThat(versionCaptor.getValue().getEditedBy()).isEqualTo("max.mustermann");

        assertThat(existing.getTitle()).isEqualTo("Neuer Titel");
        assertThat(existing.getBodyHtml()).doesNotContain("<script>"); // Sanitizing wurde angewendet
        assertThat(existing.getUpdatedBy()).isEqualTo("max.mustermann");
    }

    @Test
    @DisplayName("beim ERSTEN Speichern eines Kapitels (noch kein PageContent vorhanden) wird KEINE Version erzeugt")
    void firstSaveDoesNotCreateVersionSnapshot() {
        Chapter chapter = new Chapter("neu", null, 0);
        chapter.recalculateSlugPath();
        when(chapterRepository.findBySlugPath("neu")).thenReturn(Optional.of(chapter));
        when(pageContentRepository.findByChapter_IdAndLocale(any(), eq("de"))).thenReturn(Optional.empty());

        service.savePageContent("neu", "de", "Titel", "<p>Inhalt</p>", "editorin", null);

        verify(pageVersionRepository, never()).save(any());
        verify(pageContentRepository).save(any(PageContent.class));
    }

    @Test
    @DisplayName("createChapter berechnet den vollständigen Slug-Pfad relativ zum Elternkapitel")
    void createChapterComputesFullSlugPath() {
        Chapter parent = new Chapter("klassen", null, 0);
        parent.recalculateSlugPath();
        when(chapterRepository.findBySlugPath("klassen")).thenReturn(Optional.of(parent));
        when(chapterRepository.findByParent_IdOrderByOrderIndexAsc(any())).thenReturn(List.of());
        when(chapterRepository.save(any(Chapter.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Chapter created = service.createChapter("klassen", "barde", "Barde", Visibility.PLAYER, "admin");

        assertThat(created.getSlugPath()).isEqualTo("klassen/barde");
        verify(pageContentRepository).save(any(PageContent.class));
    }
}
