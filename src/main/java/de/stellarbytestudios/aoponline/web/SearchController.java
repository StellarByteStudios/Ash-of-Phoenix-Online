package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.service.NavigationService;
import de.stellarbytestudios.aoponline.service.SearchService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Locale;

/**
 * Freitextsuche über alle (sichtbaren) Seiten - z.B. Eingabe "Feuerball" führt direkt zur
 * entsprechenden Zauber-Seite (siehe Aufgabenstellung, Abschnitt "Navigation auf der Seite").
 */
@Controller
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final NavigationService navigationService;
    private final ViewModeSupport viewModeSupport;

    @GetMapping("/suche")
    public String search(@RequestParam(required = false) String q, Model model,
                          HttpSession session, Authentication authentication, Locale locale) {
        boolean dmMode = viewModeSupport.isDmModeActive(session, authentication);
        List<SearchService.SearchHit> hits = searchService.search(q, locale.getLanguage(), dmMode);
        model.addAttribute("query", q);
        model.addAttribute("hits", hits);
        model.addAttribute("navigation", navigationService.buildVisibleTree(dmMode, null));
        model.addAttribute("dmMode", dmMode);
        return "pages/search-results";
    }

    /** JSON-Endpunkt für die Autovervollständigung im Suchfeld (siehe static/js/search-autocomplete.js). */
    @GetMapping("/api/suche")
    @ResponseBody
    public List<SearchService.SearchHit> searchJson(@RequestParam String q, HttpSession session,
                                                      Authentication authentication, Locale locale) {
        boolean dmMode = viewModeSupport.isDmModeActive(session, authentication);
        return searchService.search(q, locale.getLanguage(), dmMode);
    }
}
