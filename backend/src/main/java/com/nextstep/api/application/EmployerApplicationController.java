package com.nextstep.api.application;

import com.nextstep.api.identity.CurrentUserHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employer/applications")
public class EmployerApplicationController {

    private final ApplicationService applicationService;

    public EmployerApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public record UpdateStageRequest(
            @NotNull ApplicationStatus status,
            @Size(max = 500) String note
    ) {
    }

    @GetMapping
    public List<ApplicationService.ApplicationDto> listApplicants() {
        var user = CurrentUserHelper.requireCurrentUser();
        return applicationService.listEmployerApplications(user.id());
    }

    @PatchMapping("/{id}/status")
    public ApplicationService.ApplicationDto updateStage(
            @PathVariable String id,
            @Valid @RequestBody UpdateStageRequest request
    ) {
        var user = CurrentUserHelper.requireCurrentUser();
        return applicationService.updateEmployerApplicationStage(
                user.id(),
                id,
                request.status(),
                request.note()
        );
    }
}
