package de.stellarbytestudios.aoponline.service;

import de.stellarbytestudios.aoponline.domain.Chapter;
import de.stellarbytestudios.aoponline.domain.Visibility;
import de.stellarbytestudios.aoponline.dto.NavigationNode;
import de.stellarbytestudios.aoponline.repository.ChapterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Baut aus der in der Datenbank gespeicherten {@link Chapter}-Baumstruktur den Baum auf,
 * der tatsächlich in der linken (bzw. auf Mobilgeräten oberen) Navigationsleiste gezeigt wird.
 *
 * <p>Zentrale Fachregel (ausführlich begründet in docs/ARCHITECTURE.md, Abschnitt "DM/Player-View"):
 * Ist ein Kapitel als {@link Visibility#DM_ONLY} markiert und der Betrachter befindet sich NICHT
 * im DM- oder Editor-Modus, wird der GESAMTE Teilbaum unterhalb (und einschließlich) dieses
 * Kapitels aus der Navigation entfernt. Das verhindert, dass z.B. unterhalb eines eigentlich
 * player-sichtbaren Kapitels einzelne DM-only Unterseiten "durchsickern".</p>
 */
@Service
@RequiredArgsConstructor
public class NavigationService {

    private final ChapterRepository chapterRepository;

    @Transactional(readOnly = true)
    public List<NavigationNode> buildVisibleTree(boolean showDmContent, String currentSlugPath) {
        List<Chapter> roots = chapterRepository.findByParentIsNullOrderByOrderIndexAsc();
        return roots.stream()
                .filter(chapter -> showDmContent || chapter.getVisibility() == Visibility.PLAYER)
                .map(chapter -> toNode(chapter, showDmContent, currentSlugPath))
                .collect(Collectors.toList());
    }

    private NavigationNode toNode(Chapter chapter, boolean showDmContent, String currentSlugPath) {
        List<NavigationNode> children = chapter.getChildren().stream()
                .filter(child -> showDmContent || child.getVisibility() == Visibility.PLAYER)
                .map(child -> toNode(child, showDmContent, currentSlugPath))
                .collect(Collectors.toList());

        return new NavigationNode(
                // Hinweis: Der Anzeigename kommt eigentlich aus PageContent (lokalisiert).
                // Für die Navigation genügt hier der Slug als Platzhalter, ChapterFacade
                // (Milestone "Mehrsprachigkeit") reichert dies später mit dem lokalisierten Titel an.
                chapter.getSlug(),
                chapter.getSlugPath(),
                chapter.getNavigationIcon() != null ? chapter.getNavigationIcon().getIconRef() : null,
                chapter.getVisibility() == Visibility.DM_ONLY,
                chapter.getSlugPath().equals(currentSlugPath),
                children
        );
    }
}
