package com.nextstep.api.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<ApplicationEntity, String> {
    List<ApplicationEntity> findByCandidateIdOrderByAppliedAtDesc(String candidateId);

    List<ApplicationEntity> findByOpportunityIdInOrderByAppliedAtDesc(Collection<String> opportunityIds);

    boolean existsByCandidateIdAndOpportunityIdAndStatusNot(
            String candidateId,
            String opportunityId,
            ApplicationStatus excludedStatus
    );

    List<ApplicationEntity> findByCvDocumentId(String cvDocumentId);

    boolean existsByCvDocumentId(String cvDocumentId);
}
