package com.nextstep.api.company;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<CompanyEntity, String> {
    Optional<CompanyEntity> findByOwnerUserId(String ownerUserId);

    boolean existsBySlugIgnoreCase(String slug);

    List<CompanyEntity> findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus status);
}
