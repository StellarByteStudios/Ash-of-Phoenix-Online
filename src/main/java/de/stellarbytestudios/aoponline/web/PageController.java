package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.service.ChapterContentService;
import de.stellarbytestudios.aoponline.service.NavigationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Öffentlicher Controller für alles, was ein Besucher LESEND aufruft:
 * Landing-Page und jede beliebige Kapitel-Unterseite unter {@code /wiki/...}.
 *
 * <p>Schreibende Operationen liegen bewusst in einem eigenen {@code EditorController}
 * (Trennung von Lese- und Schreibpfaden, auch für die Spring-Security-Konfiguration -
 * siehe SecurityConfig).</p>
 */
@org.springframework.stereotype.Controller
@RequiredArgsConstructor
public class PageController {

    private final NavigationService navigationService;
    private final ChapterContentService chapterContentService;
    private final ViewModeSupport viewModeSupport;

    @GetMapping("/")
    public String landingPage(Model model, HttpSession session, Authentication authentication) {
        boolean dmMode = viewModeSupport.isDmModeActive(session, authentication);
        model.addAttribute("navigation", navigationService.buildVisibleTree(dmMode, null));
        model.addAttribute("dmMode", dmMode);
        return "pages/landing";
    }

    /**
     * Fängt JEDEN Pfad unterhalb von /wiki/ ab (beliebig viele Segmente, z.B.
     * "/wiki/klassen/krieger/kaempfer") - die Spring-MVC-Syntax {@code {*slugPath}}
     * erlaubt genau das ("Mehrfach-Segment-Pfadvariable").
     */
    @GetMapping("/wiki/{*slugPath}")
    public String showChapter(@PathVariable String slugPath, Model model,
                               HttpSession session, Authentication authentication,
                               Locale locale, HttpServletRequest request) {
        String normalizedPath = slugPath.replaceFirst("^/", "");
        boolean dmMode = viewModeSupport.isDmModeActive(session, authentication);

        try {
            var pageView = chapterContentService.loadForDisplay(normalizedPath, locale.getLanguage(), dmMode);
            model.addAttribute("page", pageView);
            model.addAttribute("navigation", navigationService.buildVisibleTree(dmMode, normalizedPath));
            model.addAttribute("dmMode", dmMode);
            return "pages/content-page";
        } catch (NoSuchElementException notFound) {
            // Bewusst wie eine ganz normale 404 behandelt - siehe ChapterContentService:
            // DM-only Seiten sollen für Spieler nicht einmal als "existiert, aber gesperrt" erkennbar sein.
            model.addAttribute("requestedPath", normalizedPath);
            return "pages/not-found";
        }
    }
}
