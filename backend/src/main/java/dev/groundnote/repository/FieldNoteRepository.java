package dev.groundnote.repository;

import dev.groundnote.domain.FieldNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FieldNoteRepository extends JpaRepository<FieldNote, UUID> {

    Optional<FieldNote> findByClientId(String clientId);

    boolean existsByClientId(String clientId);

    List<FieldNote> findAllByOrderByCapturedAtDesc();
}
