package com.nextstep.api.opportunity;

import java.io.Serializable;
import java.util.Objects;

public class SavedOpportunityId implements Serializable {
    private String candidateId;
    private String opportunityId;

    public SavedOpportunityId() {
    }

    public SavedOpportunityId(String candidateId, String opportunityId) {
        this.candidateId = candidateId;
        this.opportunityId = opportunityId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SavedOpportunityId that)) return false;
        return Objects.equals(candidateId, that.candidateId) && Objects.equals(opportunityId, that.opportunityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(candidateId, opportunityId);
    }
}
