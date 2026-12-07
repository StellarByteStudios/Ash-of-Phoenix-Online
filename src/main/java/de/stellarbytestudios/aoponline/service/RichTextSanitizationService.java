package de.stellarbytestudios.aoponline.service;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

/**
 * Bereinigt HTML, das der CKEditor aus dem Browser an den Server sendet, BEVOR es
 * persistiert wird.
 *
 * <p><b>Sicherheitsüberlegung (siehe docs/ARCHITECTURE.md, Abschnitt "Rich-Text-Sicherheit"):</b>
 * Ein Editor-Konto ist zwar ein "vertrauenswürdiger" Benutzer, trotzdem gilt die Grundregel
 * "niemals rohem HTML aus dem Browser vertrauen" - sei es durch ein kompromittiertes
 * Editor-Konto, ein manipuliertes Browser-Plugin oder einen Bug im CKEditor selbst.
 * Deshalb wird HIER, zentral an einer einzigen Stelle, eine Positivliste (Safelist) erlaubter
 * Tags/Attribute durchgesetzt - alles andere (insbesondere {@code <script>}, Inline-Event-Handler
 * wie {@code onclick=...} oder {@code javascript:}-URLs) wird automatisch entfernt.</p>
 *
 * <p>Die Sanitization erfolgt bewusst BEIM SPEICHERN (nicht erst beim Anzeigen), damit
 * {@code PageContent.bodyHtml} immer schon "sicheres" HTML enthält und im Template
 * gefahrlos mit {@code th:utext} ausgegeben werden darf.</p>
 */
@Service
public class RichTextSanitizationService {

    private static final Safelist RULESET = Safelist.relaxed()
            // Zusätzliche, für Tabellenformatierung und Zauberbuch-Layout benötigte Tags/Attribute,
            // die in Safelist.relaxed() standardmäßig nicht enthalten sind:
            .addTags("span", "figure", "figcaption")
            .addAttributes("span", "class")
            .addAttributes("a", "class", "data-tag-key") // für die Inline-Tag-Links (siehe InlineTagResolverService)
            .addAttributes("table", "class")
            .addAttributes("img", "loading")
            .addProtocols("a", "href", "http", "https", "mailto")
            .removeTags("style"); // kein beliebiges CSS-Overriding durch Editoren

    public String sanitize(String rawHtmlFromEditor) {
        if (rawHtmlFromEditor == null) {
            return "";
        }
        return Jsoup.clean(rawHtmlFromEditor, RULESET);
    }
}
