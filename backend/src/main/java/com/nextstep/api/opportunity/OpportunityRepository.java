package com.nextstep.api.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityRepository extends JpaRepository<OpportunityEntity, String> {
    List<OpportunityEntity> findByStatusOrderByCreatedAtDesc(OpportunityStatus status);

    List<OpportunityEntity> findByCompanyIdOrderByCreatedAtDesc(String companyId);

    long countByCompanyIdAndStatus(String companyId, OpportunityStatus status);
}
