package com.nextstep.api.moderation;

import com.nextstep.api.application.ApplicationRepository;
import com.nextstep.api.candidate.CandidateProfileEntity;
import com.nextstep.api.candidate.CandidateProfileRepository;
import com.nextstep.api.common.ApiException;
import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.company.CompanyController;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.company.VerificationStatus;
import com.nextstep.api.identity.CurrentUserHelper;
import com.nextstep.api.identity.UserEntity;
import com.nextstep.api.identity.UserRepository;
import com.nextstep.api.identity.UserRole;
import com.nextstep.api.identity.UserStatus;
import com.nextstep.api.opportunity.OpportunityDto;
import com.nextstep.api.opportunity.OpportunityEntity;
import com.nextstep.api.opportunity.OpportunityRepository;
import com.nextstep.api.opportunity.OpportunityStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminModerationController {

    private final UserRepository userRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CompanyRepository companyRepository;
    private final OpportunityRepository opportunityRepository;
    private final ApplicationRepository applicationRepository;
    private final ReportRepository reportRepository;

    public AdminModerationController(
            UserRepository userRepository,
            CandidateProfileRepository candidateProfileRepository,
            CompanyRepository companyRepository,
            OpportunityRepository opportunityRepository,
            ApplicationRepository applicationRepository,
            ReportRepository reportRepository
    ) {
        this.userRepository = userRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.companyRepository = companyRepository;
        this.opportunityRepository = opportunityRepository;
        this.applicationRepository = applicationRepository;
        this.reportRepository = reportRepository;
    }

    public record PlatformMetricsResponse(
            long totalUsers,
            long totalCompanies,
            long pendingCompanies,
            long publishedOpportunities,
            long totalApplications,
            long openReports
    ) {
    }

    public record UpdateCompanyVerificationRequest(
            @NotNull VerificationStatus verificationStatus,
            List<String> verificationChecks
    ) {
    }

    public record UpdateOpportunityModerationRequest(@NotNull OpportunityStatus status) {
    }

    public record UpdateOpportunityFeaturedRequest(boolean featured) {
    }

    public record UpdateUserStatusRequest(@NotNull UserStatus status) {
    }

    public record AdminUserResponse(
            String id,
            String email,
            UserRole role,
            UserStatus status,
            String displayName,
            String companyId,
            String companyName,
            Instant createdAt
    ) {
    }

    public record ResolveReportRequest(
            @NotBlank String status,
            @Size(max = 1000) String resolutionNote
    ) {
    }

    @GetMapping("/metrics")
    public PlatformMetricsResponse getMetrics() {
        return new PlatformMetricsResponse(
                userRepository.count(),
                companyRepository.count(),
                companyRepository.findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus.PENDING).size(),
                opportunityRepository.findByStatusOrderByCreatedAtDesc(OpportunityStatus.PUBLISHED).size(),
                applicationRepository.count(),
                reportRepository.countByStatus("OPEN")
        );
    }

    @GetMapping("/companies")
    public List<CompanyController.CompanyResponse> listAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(CompanyController::toResponse)
                .toList();
    }

    @PatchMapping("/companies/{id}/verification")
    @Transactional
    public CompanyController.CompanyResponse verifyCompany(
            @PathVariable String id,
            @Valid @RequestBody UpdateCompanyVerificationRequest request
    ) {
        CompanyEntity company = companyRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMPANY_NOT_FOUND", "Company not found."));
        company.setVerificationStatus(request.verificationStatus());
        if (request.verificationChecks() != null && !request.verificationChecks().isEmpty()) {
            company.setVerificationChecksText(StringListCodec.encode(request.verificationChecks()));
        } else if (request.verificationStatus() == VerificationStatus.VERIFIED) {
            company.setVerificationChecksText(StringListCodec.encode(List.of(
                    "Business registration reviewed by admin",
                    "Official employer contact verified"
            )));
        } else if (request.verificationStatus() == VerificationStatus.REJECTED) {
            company.setVerificationChecksText(StringListCodec.encode(List.of(
                    "Verification declined by admin moderation"
            )));
        }
        return CompanyController.toResponse(companyRepository.save(company));
    }

    @GetMapping("/users")
    public List<AdminUserResponse> listAllUsers() {
        Map<String, CandidateProfileEntity> profilesByUserId = candidateProfileRepository.findAll().stream()
                .collect(Collectors.toMap(CandidateProfileEntity::getUserId, Function.identity(), (a, b) -> a));
        Map<String, CompanyEntity> companiesByOwnerId = companyRepository.findAll().stream()
                .filter(company -> company.getOwnerUserId() != null)
                .collect(Collectors.toMap(CompanyEntity::getOwnerUserId, Function.identity(), (a, b) -> a));

        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(user -> toAdminUserResponse(user, profilesByUserId.get(user.getId()), companiesByOwnerId.get(user.getId())))
                .toList();
    }

    @PatchMapping("/users/{id}/status")
    @Transactional
    public AdminUserResponse updateUserStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        var currentAdmin = CurrentUserHelper.requireCurrentUser();
        if (currentAdmin.id().equals(id) && request.status() == UserStatus.SUSPENDED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CANNOT_SUSPEND_SELF", "You cannot suspend your own administrator account.");
        }
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found."));
        user.setStatus(request.status());
        user.setUpdatedAt(Instant.now());
        UserEntity saved = userRepository.save(user);

        CandidateProfileEntity profile = candidateProfileRepository.findById(saved.getId()).orElse(null);
        CompanyEntity company = companyRepository.findByOwnerUserId(saved.getId()).orElse(null);
        return toAdminUserResponse(saved, profile, company);
    }

    private static AdminUserResponse toAdminUserResponse(
            UserEntity user,
            CandidateProfileEntity profile,
            CompanyEntity company
    ) {
        String displayName = user.getEmail().split("@")[0];
        if (user.getRole() == UserRole.ADMIN) {
            displayName = "Platform Moderator";
        } else if (user.getRole() == UserRole.CANDIDATE && profile != null && profile.getFullName() != null) {
            displayName = profile.getFullName();
        } else if (user.getRole() == UserRole.EMPLOYER && company != null && company.getName() != null) {
            displayName = company.getName();
        }
        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                displayName,
                company != null ? company.getId() : null,
                company != null ? company.getName() : null,
                user.getCreatedAt()
        );
    }

    @GetMapping("/opportunities")
    public List<OpportunityDto> listAllOpportunities() {
        Map<String, CompanyEntity> companies = companyRepository.findAll().stream()
                .collect(Collectors.toMap(CompanyEntity::getId, Function.identity()));
        return opportunityRepository.findAll()
                .stream()
                .map(opp -> OpportunityDto.from(opp, companies.get(opp.getCompanyId())))
                .toList();
    }

    @PatchMapping("/opportunities/{id}/status")
    @Transactional
    public OpportunityDto moderateOpportunity(
            @PathVariable String id,
            @Valid @RequestBody UpdateOpportunityModerationRequest request
    ) {
        OpportunityEntity opp = opportunityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found."));
        opp.setStatus(request.status());
        OpportunityEntity saved = opportunityRepository.save(opp);
        CompanyEntity company = companyRepository.findById(saved.getCompanyId()).orElse(null);
        if (company != null) {
            long count = opportunityRepository.countByCompanyIdAndStatus(company.getId(), OpportunityStatus.PUBLISHED);
            company.setOpenRolesCount((int) count);
            companyRepository.save(company);
        }
        return OpportunityDto.from(saved, company);
    }

    @PatchMapping("/opportunities/{id}/featured")
    @Transactional
    public OpportunityDto toggleFeatured(
            @PathVariable String id,
            @RequestBody UpdateOpportunityFeaturedRequest request
    ) {
        OpportunityEntity opp = opportunityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found."));
        opp.setFeatured(request.featured());
        OpportunityEntity saved = opportunityRepository.save(opp);
        CompanyEntity company = companyRepository.findById(saved.getCompanyId()).orElse(null);
        return OpportunityDto.from(saved, company);
    }

    @GetMapping("/reports")
    public List<ReportController.ReportResponse> listReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ReportController.ReportResponse::from)
                .toList();
    }

    @PatchMapping("/reports/{id}")
    @Transactional
    public ReportController.ReportResponse resolveReport(
            @PathVariable String id,
            @Valid @RequestBody ResolveReportRequest request
    ) {
        ReportEntity report = reportRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REPORT_NOT_FOUND", "Report not found."));
        report.setStatus(request.status().trim().toUpperCase());
        report.setResolutionNote(request.resolutionNote() != null ? request.resolutionNote().trim() : null);
        return ReportController.ReportResponse.from(reportRepository.save(report));
    }
}
