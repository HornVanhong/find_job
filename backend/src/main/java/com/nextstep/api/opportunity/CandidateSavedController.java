package com.nextstep.api.opportunity;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.identity.CurrentUserHelper;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/candidate/saved")
public class CandidateSavedController {

    private final SavedOpportunityRepository savedRepository;
    private final OpportunityRepository opportunityRepository;

    public CandidateSavedController(
            SavedOpportunityRepository savedRepository,
            OpportunityRepository opportunityRepository
    ) {
        this.savedRepository = savedRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @GetMapping
    public List<String> listSavedIds() {
        var user = CurrentUserHelper.requireCurrentUser();
        return savedRepository.findByCandidateIdOrderByCreatedAtDesc(user.id())
                .stream()
                .map(SavedOpportunityEntity::getOpportunityId)
                .toList();
    }

    @PutMapping("/{opportunityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void saveOpportunity(@PathVariable String opportunityId) {
        var user = CurrentUserHelper.requireCurrentUser();
        if (!opportunityRepository.existsById(opportunityId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found.");
        }
        if (savedRepository.existsByCandidateIdAndOpportunityId(user.id(), opportunityId)) {
            return;
        }
        SavedOpportunityEntity entity = new SavedOpportunityEntity();
        entity.setCandidateId(user.id());
        entity.setOpportunityId(opportunityId);
        entity.setCreatedAt(Instant.now());
        savedRepository.save(entity);
    }

    @DeleteMapping("/{opportunityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void removeSaved(@PathVariable String opportunityId) {
        var user = CurrentUserHelper.requireCurrentUser();
        savedRepository.deleteByCandidateIdAndOpportunityId(user.id(), opportunityId);
    }
}
