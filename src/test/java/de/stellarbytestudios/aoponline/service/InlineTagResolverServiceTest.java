package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.Tag;
import de.stellarbytestudios.aoponline.repository.TagRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InlineTagResolverService – Auflösung von [[tag:KEY]]-Kurzcodes")
class InlineTagResolverServiceTest {

    @Mock
    private TagRepository tagRepository;

    private InlineTagResolverService service() {
        return new InlineTagResolverService(tagRepository);
    }

    @Test
    @DisplayName("ersetzt einen bekannten Tag durch Icon + Link auf das Zielkapitel")
    void resolvesKnownTag() {
        Chapter target = new Chapter("verbrennung", null, 0);
        target.recalculateSlugPath();
        Tag burnTag = buildTag("BURN", "Verbrennung", "flame.svg", target);
        when(tagRepository.findByKey("BURN")).thenReturn(Optional.of(burnTag));

        String resolved = service().resolve("Der Zauber verursacht [[tag:BURN]].");

        assertThat(resolved)
                .contains("href=\"/wiki/verbrennung\"")
                .contains("flame.svg")
                .contains("Verbrennung")
                .doesNotContain("[[tag:BURN]]");
    }

    @Test
    @DisplayName("lässt einen unbekannten Tag-Schlüssel unverändert stehen, damit Editoren ihn bemerken")
    void leavesUnknownTagUnchanged() {
        when(tagRepository.findByKey("DOES_NOT_EXIST")).thenReturn(Optional.empty());

        String resolved = service().resolve("Text mit [[tag:DOES_NOT_EXIST]] Tag.");

        assertThat(resolved).contains("[[tag:DOES_NOT_EXIST]]");
    }

    @Test
    @DisplayName("löst mehrere unterschiedliche Tags im selben Text korrekt auf")
    void resolvesMultipleTagsInSameText() {
        Chapter burnTarget = new Chapter("verbrennung", null, 0);
        burnTarget.recalculateSlugPath();
        Chapter poisonTarget = new Chapter("gift", null, 0);
        poisonTarget.recalculateSlugPath();

        when(tagRepository.findByKey("BURN")).thenReturn(Optional.of(buildTag("BURN", "Verbrennung", "flame.svg", burnTarget)));
        when(tagRepository.findByKey("POISON")).thenReturn(Optional.of(buildTag("POISON", "Gift", "poison-vial.svg", poisonTarget)));

        String resolved = service().resolve("Effekte: [[tag:BURN]] und [[tag:POISON]].");

        assertThat(resolved).contains("flame.svg").contains("poison-vial.svg");
    }

    @Test
    @DisplayName("lässt Texte ohne jeden Tag-Kurzcode unverändert")
    void leavesPlainTextUntouched() {
        String plain = "<p>Ganz normaler Text ohne Tags.</p>";

        assertThat(service().resolve(plain)).isEqualTo(plain);
    }

    private Tag buildTag(String key, String labelDe, String iconRef, Chapter target) {
        Tag tag = new Tag(key, labelDe, iconRef);
        setField(tag, "targetChapter", target);
        return tag;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = Tag.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
