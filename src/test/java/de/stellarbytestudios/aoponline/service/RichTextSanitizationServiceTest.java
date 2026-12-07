package de.stellarbytestudios.aoponline.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RichTextSanitizationService – Sicherheits-Bereinigung von CKEditor-HTML")
class RichTextSanitizationServiceTest {

    private final RichTextSanitizationService service = new RichTextSanitizationService();

    @Test
    @DisplayName("entfernt <script>-Tags vollständig")
    void removesScriptTags() {
        String malicious = "<p>Text</p><script>alert('XSS')</script>";

        String cleaned = service.sanitize(malicious);

        assertThat(cleaned).doesNotContain("<script>").doesNotContain("alert(");
        assertThat(cleaned).contains("Text");
    }

    @Test
    @DisplayName("entfernt Inline-Event-Handler wie onclick")
    void removesInlineEventHandlers() {
        String malicious = "<p onclick=\"stealCookies()\">Klick mich</p>";

        String cleaned = service.sanitize(malicious);

        assertThat(cleaned).doesNotContain("onclick");
        assertThat(cleaned).contains("Klick mich");
    }

    @Test
    @DisplayName("entfernt javascript:-Links, behält aber normale http(s)-Links")
    void stripsJavascriptProtocolButKeepsHttpLinks() {
        String mixed = "<a href=\"javascript:alert(1)\">böse</a> <a href=\"https://example.com\">gut</a>";

        String cleaned = service.sanitize(mixed);

        assertThat(cleaned).doesNotContain("javascript:");
        assertThat(cleaned).contains("https://example.com");
    }

    @Test
    @DisplayName("behält normale Formatierungen (fett, Tabellen, Überschriften) und erzeugte Tag-Links")
    void keepsAllowedFormattingAndTagLinks() {
        String input = "<h2>Überschrift</h2><p><b>fett</b></p>"
                + "<table><tr><td>Zelle</td></tr></table>"
                + "<a class=\"aop-tag-link\" data-tag-key=\"BURN\" href=\"/wiki/x\">Verbrennung</a>";

        String cleaned = service.sanitize(input);

        assertThat(cleaned).contains("<h2>Überschrift</h2>")
                .contains("<b>fett</b>")
                .contains("<table>")
                .contains("data-tag-key=\"BURN\"");
    }

    @Test
    @DisplayName("gibt bei null-Eingabe einen leeren String zurück, statt eine Exception zu werfen")
    void handlesNullGracefully() {
        assertThat(service.sanitize(null)).isEmpty();
    }
}
