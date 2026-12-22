package com.nextstep.api.moderation;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.identity.CurrentUserHelper;
import com.nextstep.api.opportunity.OpportunityRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportRepository reportRepository;
    private final OpportunityRepository opportunityRepository;

    public ReportController(
            ReportRepository reportRepository,
            OpportunityRepository opportunityRepository
    ) {
        this.reportRepository = reportRepository;
        this.opportunityRepository = opportunityRepository;
    }

    public record CreateReportRequest(
            @NotBlank String opportunityId,
            @NotBlank @Size(min = 3, max = 120) String reason,
            @NotBlank @Size(min = 10, max = 1500) String description
    ) {
    }

    public record ReportResponse(
            String id,
            String opportunityId,
            String reason,
            String description,
            String status,
            String resolutionNote,
            Instant createdAt
    ) {
        public static ReportResponse from(ReportEntity entity) {
            return new ReportResponse(
                    entity.getId(),
                    entity.getOpportunityId(),
                    entity.getReason(),
                    entity.getDescription(),
                    entity.getStatus(),
                    entity.getResolutionNote(),
                    entity.getCreatedAt()
            );
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse submitReport(@Valid @RequestBody CreateReportRequest request) {
        var user = CurrentUserHelper.requireCurrentUser();
        if (!opportunityRepository.existsById(request.opportunityId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found.");
        }

        ReportEntity report = new ReportEntity();
        report.setId("rep-" + UUID.randomUUID().toString().substring(0, 12));
        report.setReporterUserId(user.id());
        report.setOpportunityId(request.opportunityId());
        report.setReason(request.reason().trim());
        report.setDescription(request.description().trim());
        report.setStatus("OPEN");
        report.setCreatedAt(Instant.now());
        return ReportResponse.from(reportRepository.save(report));
    }
}
