package com.nextstep.api.document;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, String> {
    Optional<DocumentEntity> findFirstByOwnerUserIdAndIsPrimaryCvTrueOrderByCreatedAtDesc(String ownerUserId);

    List<DocumentEntity> findByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);
}
