package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Tag;
import de.stellarbytestudios.aoponline.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Löst den im CKEditor eingegebenen Kurzcode {@code [[tag:SCHLUESSEL]]} in echtes HTML auf:
 * ein Icon (z.B. Flamme) plus Link auf die Zielseite (z.B. das Kapitel "Verbrennung").
 *
 * <p>Beispiel: Ein Zauber-Text wie
 * {@code "Der Feuerball fügt Schaden zu und verursacht [[tag:BURN]]."}
 * wird beim Anzeigen zu
 * {@code "... und verursacht <a href='/wiki/zusatzeffekte/verbrennung' data-tag-key='BURN'>
 * <img src='/images/icons/flame.svg'/> Verbrennung</a>."}</p>
 *
 * <p>Der Kurzcode wird ABSICHTLICH im rohen Editor-Text belassen (nicht beim Speichern
 * in HTML aufgelöst), damit ein Umbenennen/Verschieben des Zielkapitels automatisch auf
 * ALLEN Seiten nachgezogen wird, die diesen Tag referenzieren, ohne dass alte Seiten erneut
 * gespeichert werden müssten. Die Auflösung passiert daher serverseitig bei jedem Seitenaufruf
 * in {@code ChapterContentService#renderForDisplay}.</p>
 */
@Service
@RequiredArgsConstructor
public class InlineTagResolverService {

    private static final Pattern TAG_PATTERN = Pattern.compile("\\[\\[tag:([A-Z0-9_]+)]]");

    private final TagRepository tagRepository;

    public String resolve(String bodyHtml) {
        if (bodyHtml == null || bodyHtml.isBlank()) {
            return bodyHtml;
        }
        Matcher matcher = TAG_PATTERN.matcher(bodyHtml);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String replacement = tagRepository.findByKey(key)
                    .map(this::renderTagLink)
                    .orElse(matcher.group(0)); // unbekannter Tag -> unverändert stehen lassen (sichtbar für Editor)
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private String renderTagLink(Tag tag) {
        String href = tag.getTargetChapter() != null
                ? "/wiki/" + tag.getTargetChapter().getSlugPath()
                : "#";
        return """
                <a class="aop-tag-link" href="%s" data-tag-key="%s" title="%s">\
                <img class="aop-tag-icon" src="/images/icons/%s" alt="%s"/>%s</a>\
                """.formatted(href, tag.getKey(), tag.getLabelDe(), tag.getIconRef(), tag.getLabelDe(), tag.getLabelDe());
    }
}
