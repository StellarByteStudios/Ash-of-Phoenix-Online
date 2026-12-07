package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.service.ChapterContentService;
import de.stellarbytestudios.aoponline.service.ChapterEditingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

/**
 * Schreibende Operationen auf dem Regelwerk. Jeder Pfad hier ist über
 * {@code SecurityConfig.securityFilterChain} bereits auf eingeloggte Editoren beschränkt;
 * die zusätzliche {@code @PreAuthorize}-Annotation dient als zweite, methodenscharfe
 * Absicherung ("defense in depth") und macht die Regel direkt am Code sichtbar.
 */
// Hinweis zur Routenauflösung: "/editor/charakterbogen" wird durch die SPEZIFISCHERE Zuordnung
// in CharacterSheetController bedient, nicht durch den hier definierten generischen Catch-All-Pfad
// "/editor/{*slugPath}" - Spring MVC wählt bei mehreren passenden Mappings grundsätzlich das
// genauere (weniger Wildcards enthaltende) Muster aus.
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('EDITOR', 'ADMIN')")
public class EditorController {

    private final ChapterContentService chapterContentService;
    private final ChapterEditingService chapterEditingService;

    @GetMapping("/editor/{*slugPath}")
    public String showEditor(@PathVariable String slugPath, Model model, Locale locale) {
        String normalizedPath = slugPath.replaceFirst("^/", "");
        var pageView = chapterContentService.loadForDisplay(normalizedPath, locale.getLanguage(), true);
        model.addAttribute("page", pageView);
        return "pages/editor-richtext";
    }

    @PostMapping("/editor/{*slugPath}")
    public String saveContent(@PathVariable String slugPath,
                               @RequestParam String title,
                               @RequestParam("bodyHtml") String rawHtmlFromCkEditor,
                               @RequestParam(required = false) String changeComment,
                               Locale locale, Authentication authentication) {
        String normalizedPath = slugPath.replaceFirst("^/", "");
        chapterEditingService.savePageContent(
                normalizedPath, locale.getLanguage(), title, rawHtmlFromCkEditor,
                authentication.getName(), changeComment
        );
        return "redirect:/wiki/" + normalizedPath;
    }

    @GetMapping("/editor/neu")
    public String showCreateChapterForm() {
        return "pages/editor-new-chapter";
    }

    @PostMapping("/editor/neu")
    public String createChapter(@RequestParam(required = false) String parentSlugPath,
                                 @RequestParam String slug,
                                 @RequestParam String title,
                                 @RequestParam(defaultValue = "PLAYER") Visibility visibility,
                                 Authentication authentication) {
        var chapter = chapterEditingService.createChapter(
                blankToNull(parentSlugPath), slug, title, visibility, authentication.getName()
        );
        return "redirect:/editor/" + chapter.getSlugPath();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
