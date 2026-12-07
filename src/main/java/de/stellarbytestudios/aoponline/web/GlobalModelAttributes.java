package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.dto.NavigationNode;
import de.stellarbytestudios.aoponline.service.NavigationService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Stellt sicher, dass {@code layout/base.html} (das von JEDER Seite eingebunden wird - auch den
 * Editor-/Login-/DM-Kennungs-Formularen) IMMER die beiden Model-Attribute {@code navigation} und
 * {@code dmMode} vorfindet.
 *
 * <p><b>Warum zentral statt in jedem Controller einzeln?</b> Ursprünglich setzte nur
 * {@code PageController} und {@code SearchController} diese Attribute händisch - das führte dazu,
 * dass z.B. das Login-Formular ({@code AuthViewController}) sie VERGAS zu setzen, wodurch die
 * rekursive Navigationsleiste (die in {@code fragments/sidebar.html} über {@code th:each} iteriert)
 * beim Rendern mit einer {@code null}-Liste abgestürzt wäre. {@code @ModelAttribute}-Methoden in
 * einem {@code @ControllerAdvice} laufen vor JEDER Controller-Methode in der gesamten Anwendung -
 * ein einzelner Controller kann diese Standardwerte bei Bedarf trotzdem überschreiben (z.B. tut
 * das {@code PageController}, um den aktuell aktiven Navigationseintrag hervorzuheben).</p>
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final NavigationService navigationService;
    private final ViewModeSupport viewModeSupport;

    @ModelAttribute("dmMode")
    public boolean dmMode(HttpSession session, Authentication authentication) {
        return viewModeSupport.isDmModeActive(session, authentication);
    }

    @ModelAttribute("navigation")
    public List<NavigationNode> navigation(HttpSession session, Authentication authentication) {
        boolean dmMode = viewModeSupport.isDmModeActive(session, authentication);
        // Der aktuell aktive Seitenpfad (für die Hervorhebung in der Navigation) ist hier bewusst
        // NICHT bekannt - das würde eine Pfad-Auswertung erfordern, die für JEDE denkbare Route
        // dieser Anwendung dupliziert werden müsste. Controller, denen die Hervorhebung wichtig
        // ist (aktuell: PageController), überschreiben dieses Standard-Attribut gezielt selbst.
        return navigationService.buildVisibleTree(dmMode, null);
    }
}
