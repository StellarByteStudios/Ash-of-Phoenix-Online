package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.dto.PageView;
import de.stellarbytestudios.aoponline.service.ChapterContentService;
import de.stellarbytestudios.aoponline.service.NavigationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testet NUR die Web-Schicht (Controller + Thymeleaf-Rendering) isoliert - Service-Schicht wird
 * mit Mockito-Mocks ersetzt, es ist KEINE Datenbank involviert (schnell, deterministisch).
 *
 * <p>{@code addFilters = false}: Die Spring-Security-Filterkette wird für diesen reinen
 * MVC-Rendering-Test bewusst deaktiviert, da Authentifizierung/Autorisierung bereits gezielt in
 * {@code SecurityIntegrationTest} (siehe integration-Paket) geprüft wird - Testverantwortlichkeiten
 * sollen sich nicht überschneiden (siehe docs/ARCHITECTURE.md, Abschnitt "Testarchitektur").</p>
 */
@WebMvcTest(controllers = PageController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ViewModeSupport.class)
@DisplayName("PageController – HTTP-Verhalten der öffentlichen Lese-Endpunkte")
class PageControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NavigationService navigationService;

    @MockBean
    private ChapterContentService chapterContentService;

    @Test
    @DisplayName("GET / liefert 200 und rendert die Landing-Page")
    void landingPageReturnsOk() throws Exception {
        when(navigationService.buildVisibleTree(anyBoolean(), any())).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/landing"));
    }

    @Test
    @DisplayName("GET /wiki/{bekannter Pfad} liefert 200 und übergibt die Seite ans Model")
    void knownChapterReturnsOk() throws Exception {
        PageView view = new PageView("Verbrennung", "grundmechaniken/zusatzeffekte/verbrennung",
                "<p>Testinhalt</p>", false, false, List.of(), List.of());
        when(chapterContentService.loadForDisplay(anyString(), anyString(), anyBoolean())).thenReturn(view);
        when(navigationService.buildVisibleTree(anyBoolean(), any())).thenReturn(List.of());

        mockMvc.perform(get("/wiki/grundmechaniken/zusatzeffekte/verbrennung"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/content-page"))
                .andExpect(model().attribute("page", view));
    }

    @Test
    @DisplayName("GET /wiki/{unbekannter Pfad} liefert die Nicht-gefunden-Seite statt eines Serverfehlers")
    void unknownChapterRendersNotFoundPage() throws Exception {
        when(chapterContentService.loadForDisplay(anyString(), anyString(), anyBoolean()))
                .thenThrow(new NoSuchElementException("nicht gefunden"));
        when(navigationService.buildVisibleTree(anyBoolean(), any())).thenReturn(List.of());

        mockMvc.perform(get("/wiki/nicht-existierender-pfad"))
                .andExpect(view().name("pages/not-found"));
    }

    private static <T> T any() {
        return org.mockito.ArgumentMatchers.any();
    }
}
