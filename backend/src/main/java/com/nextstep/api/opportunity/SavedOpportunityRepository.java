package com.nextstep.api.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedOpportunityRepository extends JpaRepository<SavedOpportunityEntity, SavedOpportunityId> {
    List<SavedOpportunityEntity> findByCandidateIdOrderByCreatedAtDesc(String candidateId);

    boolean existsByCandidateIdAndOpportunityId(String candidateId, String opportunityId);

    void deleteByCandidateIdAndOpportunityId(String candidateId, String opportunityId);
}
