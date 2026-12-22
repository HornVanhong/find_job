package com.nextstep.api.application;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.document.DocumentController;
import com.nextstep.api.document.DocumentEntity;
import com.nextstep.api.document.DocumentRepository;
import com.nextstep.api.opportunity.OpportunityEntity;
import com.nextstep.api.opportunity.OpportunityRepository;
import com.nextstep.api.opportunity.OpportunityStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationEventRepository eventRepository;
    private final OpportunityRepository opportunityRepository;
    private final CompanyRepository companyRepository;
    private final DocumentRepository documentRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ApplicationEventRepository eventRepository,
            OpportunityRepository opportunityRepository,
            CompanyRepository companyRepository,
            DocumentRepository documentRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.eventRepository = eventRepository;
        this.opportunityRepository = opportunityRepository;
        this.companyRepository = companyRepository;
        this.documentRepository = documentRepository;
    }

    public record ApplicationEventDto(
            String id,
            String oldStatus,
            String newStatus,
            String note,
            Instant createdAt
    ) {
        public static ApplicationEventDto from(ApplicationEventEntity entity) {
            return new ApplicationEventDto(
                    entity.getId(),
                    entity.getOldStatus() != null ? entity.getOldStatus().name() : null,
                    entity.getNewStatus().name(),
                    entity.getNote(),
                    entity.getCreatedAt()
            );
        }
    }

    public record ApplicationDto(
            String id,
            String opportunityId,
            String opportunityTitle,
            String companyId,
            String companyName,
            String location,
            String salaryRange,
            String candidateId,
            String fullName,
            String email,
            String phone,
            String applicantLocation,
            String portfolioUrl,
            String coverLetter,
            DocumentController.DocumentResponse cvDocument,
            List<String> confirmedChecklistItems,
            String status,
            Instant appliedAt,
            List<ApplicationEventDto> events,
            boolean isSample
    ) {
    }

    @Transactional
    public ApplicationDto submitApplication(
            String candidateId,
            String opportunityId,
            String cvDocumentId,
            String fullName,
            String email,
            String phone,
            String applicantLocation,
            String portfolioUrl,
            String coverLetter,
            List<String> confirmedChecklistItems
    ) {
        OpportunityEntity opp = opportunityRepository.findById(opportunityId)
                .filter(item -> item.getStatus() == OpportunityStatus.PUBLISHED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity is unavailable."));

        if (applicationRepository.existsByCandidateIdAndOpportunityIdAndStatusNot(
                candidateId,
                opportunityId,
                ApplicationStatus.WITHDRAWN
        )) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_APPLICATION", "You already have an active application for this opportunity.");
        }

        DocumentEntity doc = documentRepository.findById(cvDocumentId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "CV_DOCUMENT_NOT_FOUND", "Please attach an uploaded CV document."));
        if (!doc.getOwnerUserId().equals(candidateId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You can only attach your own CV document.");
        }

        Instant now = Instant.now();
        ApplicationEntity app = new ApplicationEntity();
        app.setId("app-" + UUID.randomUUID().toString().substring(0, 12));
        app.setOpportunityId(opp.getId());
        app.setCandidateId(candidateId);
        app.setCvDocumentId(doc.getId());
        app.setApplicantName(fullName.trim());
        app.setApplicantEmail(email.trim());
        app.setApplicantPhone(phone.trim());
        app.setApplicantLocation(applicantLocation.trim());
        app.setPortfolioUrl(portfolioUrl != null && !portfolioUrl.isBlank() ? portfolioUrl.trim() : null);
        app.setCoverLetter(coverLetter != null && !coverLetter.isBlank() ? coverLetter.trim() : null);
        app.setConfirmedChecklistText(StringListCodec.encode(confirmedChecklistItems));
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setAppliedAt(now);
        app.setSample(opp.isSample());
        applicationRepository.save(app);

        ApplicationEventEntity event = new ApplicationEventEntity();
        event.setId("evt-" + UUID.randomUUID().toString().substring(0, 12));
        event.setApplicationId(app.getId());
        event.setActorUserId(candidateId);
        event.setOldStatus(null);
        event.setNewStatus(ApplicationStatus.SUBMITTED);
        event.setNote("Application submitted with attached CV.");
        event.setCreatedAt(now);
        eventRepository.save(event);

        return toDto(app);
    }

    public List<ApplicationDto> listCandidateApplications(String candidateId) {
        return applicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidateId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ApplicationDto withdrawCandidateApplication(String candidateId, String applicationId) {
        ApplicationEntity app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND", "Application not found."));
        if (!app.getCandidateId().equals(candidateId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You cannot withdraw another candidate's application.");
        }
        if (app.getStatus() == ApplicationStatus.WITHDRAWN) {
            return toDto(app);
        }

        ApplicationStatus oldStatus = app.getStatus();
        app.setStatus(ApplicationStatus.WITHDRAWN);
        applicationRepository.save(app);

        recordEvent(app.getId(), candidateId, oldStatus, ApplicationStatus.WITHDRAWN, "Withdrawn by candidate.");
        return toDto(app);
    }

    public List<ApplicationDto> listEmployerApplications(String employerUserId) {
        CompanyEntity company = companyRepository.findByOwnerUserId(employerUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "COMPANY_PROFILE_REQUIRED", "Create your company profile first."));
        List<String> oppIds = opportunityRepository.findByCompanyIdOrderByCreatedAtDesc(company.getId())
                .stream()
                .map(OpportunityEntity::getId)
                .toList();
        if (oppIds.isEmpty()) {
            return List.of();
        }
        return applicationRepository.findByOpportunityIdInOrderByAppliedAtDesc(oppIds)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ApplicationDto updateEmployerApplicationStage(
            String employerUserId,
            String applicationId,
            ApplicationStatus nextStatus,
            String note
    ) {
        if (nextStatus == null || nextStatus == ApplicationStatus.WITHDRAWN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_STAGE", "Employers can set status to SUBMITTED, IN_REVIEW, INTERVIEW, HIRED, or REJECTED.");
        }

        CompanyEntity company = companyRepository.findByOwnerUserId(employerUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "COMPANY_PROFILE_REQUIRED", "Create your company profile first."));
        ApplicationEntity app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND", "Application not found."));
        OpportunityEntity opp = opportunityRepository.findById(app.getOpportunityId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found."));

        if (!company.getId().equals(opp.getCompanyId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You can only review applicants for your own company.");
        }
        if (app.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "APPLICATION_WITHDRAWN", "Cannot update a withdrawn application.");
        }

        ApplicationStatus oldStatus = app.getStatus();
        app.setStatus(nextStatus);
        applicationRepository.save(app);

        String auditNote = note != null && !note.isBlank()
                ? note.trim()
                : "Application stage updated to " + nextStatus.name() + " by employer.";
        recordEvent(app.getId(), employerUserId, oldStatus, nextStatus, auditNote);
        return toDto(app);
    }

    private void recordEvent(
            String applicationId,
            String actorUserId,
            ApplicationStatus oldStatus,
            ApplicationStatus newStatus,
            String note
    ) {
        ApplicationEventEntity event = new ApplicationEventEntity();
        event.setId("evt-" + UUID.randomUUID().toString().substring(0, 12));
        event.setApplicationId(applicationId);
        event.setActorUserId(actorUserId);
        event.setOldStatus(oldStatus);
        event.setNewStatus(newStatus);
        event.setNote(note);
        event.setCreatedAt(Instant.now());
        eventRepository.save(event);
    }

    private ApplicationDto toDto(ApplicationEntity app) {
        OpportunityEntity opp = opportunityRepository.findById(app.getOpportunityId()).orElse(null);
        CompanyEntity company = opp != null ? companyRepository.findById(opp.getCompanyId()).orElse(null) : null;
        DocumentEntity doc = documentRepository.findById(app.getCvDocumentId()).orElse(null);
        List<ApplicationEventDto> events = eventRepository.findByApplicationIdOrderByCreatedAtAsc(app.getId())
                .stream()
                .map(ApplicationEventDto::from)
                .toList();

        return new ApplicationDto(
                app.getId(),
                app.getOpportunityId(),
                opp != null ? opp.getTitle() : app.getOpportunityId(),
                company != null ? company.getId() : "",
                company != null ? company.getName() : "NextStep Partner",
                opp != null ? opp.getLocation() : app.getApplicantLocation(),
                opp != null ? opp.getSalaryRange() : "",
                app.getCandidateId(),
                app.getApplicantName(),
                app.getApplicantEmail(),
                app.getApplicantPhone(),
                app.getApplicantLocation(),
                app.getPortfolioUrl(),
                app.getCoverLetter(),
                doc != null ? DocumentController.DocumentResponse.from(doc) : null,
                StringListCodec.decode(app.getConfirmedChecklistText()),
                app.getStatus().name(),
                app.getAppliedAt(),
                events,
                app.isSample()
        );
    }
}
