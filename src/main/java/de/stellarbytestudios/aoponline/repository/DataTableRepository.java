package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.DataTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DataTableRepository extends JpaRepository<DataTable, Long> {

    List<DataTable> findByChapter_IdOrderByOrderIndexAsc(Long chapterId);
}
