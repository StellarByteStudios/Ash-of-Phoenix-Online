package de.stellarbytestudios.aoponline.repository;

import de.stellarbytestudios.aoponline.domain.EditorAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EditorAccountRepository extends JpaRepository<EditorAccount, Long> {

    Optional<EditorAccount> findByUsername(String username);
}
