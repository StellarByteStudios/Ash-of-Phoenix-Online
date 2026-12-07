package de.stellarbytestudios.aoponline.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

/**
 * Stellt an einer zentralen Stelle fest, ob der aktuelle Besucher DM-Inhalte sehen darf.
 *
 * <p>Das ist der Fall, wenn ENTWEDER</p>
 * <ul>
 *   <li>die Sitzung das Attribut {@value #SESSION_ATTRIBUTE} = {@code true} gesetzt hat
 *       (manuell über {@code ViewModeController} nach Eingabe der DM-Kennung aktiviert), ODER</li>
 *   <li>die Person als Editor/Admin eingeloggt ist (Editoren sollen beim Schreiben immer
 *       alles sehen können, auch ohne zusätzlich die DM-Kennung einzugeben).</li>
 * </ul>
 */
@Component
public class ViewModeSupport {

    public static final String SESSION_ATTRIBUTE = "aop.viewMode.dm";

    public boolean isDmModeActive(HttpSession session, Authentication authentication) {
        boolean sessionFlag = session != null && Boolean.TRUE.equals(session.getAttribute(SESSION_ATTRIBUTE));
        boolean isEditor = authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(a -> a.equals("ROLE_EDITOR") || a.equals("ROLE_ADMIN"));
        return sessionFlag || isEditor;
    }
}
