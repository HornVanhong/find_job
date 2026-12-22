package com.nextstep.api.opportunity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "saved_opportunities")
@IdClass(SavedOpportunityId.class)
public class SavedOpportunityEntity {

    @Id
    @Column(name = "candidate_id", length = 36, nullable = false)
    private String candidateId;

    @Id
    @Column(name = "opportunity_id", length = 64, nullable = false)
    private String opportunityId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public void setOpportunityId(String opportunityId) {
        this.opportunityId = opportunityId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
