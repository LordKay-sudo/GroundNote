package dev.groundnote.repository;

import dev.groundnote.domain.ProcessingDeadLetter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessingDeadLetterRepository extends JpaRepository<ProcessingDeadLetter, UUID> {
}
