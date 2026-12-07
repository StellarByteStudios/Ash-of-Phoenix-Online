package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByKey(String key);
}
