package com.nextstep.api.application;

import com.nextstep.api.identity.CurrentUserHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/candidate/applications")
public class CandidateApplicationController {

    private final ApplicationService applicationService;

    public CandidateApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public record SubmitApplicationRequest(
            @NotBlank String opportunityId,
            @NotBlank String cvDocumentId,
            @NotBlank @Size(min = 2, max = 160) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 7, max = 40) String phone,
            @NotBlank @Size(max = 120) String location,
            @Size(max = 500) String portfolioUrl,
            @Size(max = 800) String coverLetter,
            List<String> confirmedChecklistItems
    ) {
    }

    @GetMapping
    public List<ApplicationService.ApplicationDto> listMyApplications() {
        var user = CurrentUserHelper.requireCurrentUser();
        return applicationService.listCandidateApplications(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationService.ApplicationDto submitApplication(
            @Valid @RequestBody SubmitApplicationRequest request
    ) {
        var user = CurrentUserHelper.requireCurrentUser();
        return applicationService.submitApplication(
                user.id(),
                request.opportunityId(),
                request.cvDocumentId(),
                request.fullName(),
                request.email(),
                request.phone(),
                request.location(),
                request.portfolioUrl(),
                request.coverLetter(),
                request.confirmedChecklistItems()
        );
    }

    @PostMapping("/{id}/withdraw")
    public ApplicationService.ApplicationDto withdrawApplication(@PathVariable String id) {
        var user = CurrentUserHelper.requireCurrentUser();
        return applicationService.withdrawCandidateApplication(user.id(), id);
    }
}
