package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.PageVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PageVersionRepository extends JpaRepository<PageVersion, Long> {

    List<PageVersion> findByChapter_IdAndLocaleOrderByCreatedAtDesc(Long chapterId, String locale);
}
