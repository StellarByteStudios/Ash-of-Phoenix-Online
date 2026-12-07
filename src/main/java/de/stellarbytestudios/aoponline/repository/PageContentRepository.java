package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.PageContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PageContentRepository extends JpaRepository<PageContent, Long> {

    Optional<PageContent> findByChapter_IdAndLocale(Long chapterId, String locale);

    /**
     * Sehr einfache Volltextsuche (Milestone 1). Funktioniert datenbankunabhängig (H2 + Postgres),
     * ist aber NICHT so performant/relevant-sortiert wie eine echte Volltextsuche.
     * Upgrade-Pfad: Postgres tsvector + GIN-Index, siehe docs/ARCHITECTURE.md Abschnitt "Suche".
     */
    @Query("""
           SELECT pc FROM PageContent pc
           WHERE pc.locale = :locale
             AND (LOWER(pc.title) LIKE LOWER(CONCAT('%', :term, '%'))
                  OR LOWER(pc.bodyHtml) LIKE LOWER(CONCAT('%', :term, '%')))
           """)
    List<PageContent> searchByTerm(@Param("term") String term, @Param("locale") String locale);
}
