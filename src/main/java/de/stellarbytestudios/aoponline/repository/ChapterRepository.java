package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Kapitel-Baumstruktur.
 *
 * Bewusst einfach gehalten (Spring Data generiert die Abfragen aus den Methodennamen) -
 * die eigentliche "Baum-Logik" (z.B. Sichtbarkeits-Filterung) gehört NICHT hierher,
 * sondern in {@code NavigationService} (Trennung von Datenzugriff und Fachlogik,
 * siehe docs/ARCHITECTURE.md Abschnitt "Schichtenarchitektur").
 */
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    Optional<Chapter> findBySlugPath(String slugPath);

    List<Chapter> findByParentIsNullOrderByOrderIndexAsc();

    List<Chapter> findByParent_IdOrderByOrderIndexAsc(Long parentId);
}
