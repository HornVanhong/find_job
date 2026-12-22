package com.nextstep.api.opportunity;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.identity.CurrentUserHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/v1/employer/opportunities")
public class EmployerOpportunityController {

    private final OpportunityRepository opportunityRepository;
    private final CompanyRepository companyRepository;

    public EmployerOpportunityController(
            OpportunityRepository opportunityRepository,
            CompanyRepository companyRepository
    ) {
        this.opportunityRepository = opportunityRepository;
        this.companyRepository = companyRepository;
    }

    public record SaveOpportunityRequest(
            @NotBlank @Size(min = 3, max = 200) String title,
            @NotBlank @Size(min = 10, max = 2000) String summary,
            @NotBlank String type,
            @NotBlank String experienceLevel,
            @NotBlank String location,
            @NotBlank String workMode,
            @NotBlank String salaryRange,
            @Min(0) int salaryMin,
            @Min(0) int salaryMax,
            @NotBlank String deadline,
            @Size(max = 255) String telegramUrl,
            @Size(max = 500) String mapUrl,
            List<String> responsibilities,
            List<String> requiredSkills,
            List<String> readinessChecklist,
            OpportunityStatus status
    ) {
    }

    public record UpdateStatusRequest(OpportunityStatus status) {
    }

    @GetMapping
    public List<OpportunityDto> listMyOpportunities() {
        CompanyEntity company = requireOwnedCompany();
        return opportunityRepository.findByCompanyIdOrderByCreatedAtDesc(company.getId())
                .stream()
                .map(entity -> OpportunityDto.from(entity, company))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public OpportunityDto createOpportunity(@Valid @RequestBody SaveOpportunityRequest request) {
        CompanyEntity company = requireOwnedCompany();
        OpportunityEntity entity = new OpportunityEntity();
        entity.setId("opp-" + UUID.randomUUID().toString().substring(0, 8));
        entity.setCompanyId(company.getId());
        entity.setCreatedAt(Instant.now());
        entity.setPostedLabel("New role");
        entity.setSample(false);
        entity.setFeatured(false);
        applyFields(entity, request);
        entity.setStatus(request.status() != null ? request.status() : OpportunityStatus.PUBLISHED);
        OpportunityEntity saved = opportunityRepository.save(entity);
        syncOpenRolesCount(company);
        return OpportunityDto.from(saved, company);
    }

    @PatchMapping("/{id}")
    @Transactional
    public OpportunityDto updateOpportunity(
            @PathVariable String id,
            @Valid @RequestBody SaveOpportunityRequest request
    ) {
        CompanyEntity company = requireOwnedCompany();
        OpportunityEntity entity = requireOwnedOpportunity(id, company);
        applyFields(entity, request);
        if (request.status() != null) {
            entity.setStatus(request.status());
        }
        OpportunityEntity saved = opportunityRepository.save(entity);
        syncOpenRolesCount(company);
        return OpportunityDto.from(saved, company);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public OpportunityDto updateStatus(
            @PathVariable String id,
            @RequestBody UpdateStatusRequest request
    ) {
        CompanyEntity company = requireOwnedCompany();
        OpportunityEntity entity = requireOwnedOpportunity(id, company);
        if (request.status() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "STATUS_REQUIRED", "Opportunity status is required.");
        }
        entity.setStatus(request.status());
        OpportunityEntity saved = opportunityRepository.save(entity);
        syncOpenRolesCount(company);
        return OpportunityDto.from(saved, company);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteOpportunity(@PathVariable String id) {
        CompanyEntity company = requireOwnedCompany();
        OpportunityEntity entity = requireOwnedOpportunity(id, company);
        opportunityRepository.delete(entity);
        opportunityRepository.flush();
        syncOpenRolesCount(company);
    }

    private CompanyEntity requireOwnedCompany() {
        var user = CurrentUserHelper.requireCurrentUser();
        return companyRepository.findByOwnerUserId(user.id())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "COMPANY_PROFILE_REQUIRED",
                        "Create your company profile first before managing opportunities."
                ));
    }

    private OpportunityEntity requireOwnedOpportunity(String id, CompanyEntity company) {
        OpportunityEntity entity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found."));
        if (!company.getId().equals(entity.getCompanyId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You can only manage your own company's opportunities.");
        }
        return entity;
    }

    private void applyFields(OpportunityEntity entity, SaveOpportunityRequest req) {
        entity.setTitle(req.title().trim());
        entity.setSummary(req.summary().trim());
        entity.setType(req.type().trim());
        entity.setExperienceLevel(req.experienceLevel().trim());
        entity.setLocation(req.location().trim());
        entity.setWorkMode(req.workMode().trim());
        entity.setSalaryRange(req.salaryRange().trim());
        entity.setSalaryMin(req.salaryMin());
        entity.setSalaryMax(Math.max(req.salaryMin(), req.salaryMax()));
        entity.setDeadline(req.deadline().trim());
        entity.setTelegramUrl(normalizeTelegramUrl(req.telegramUrl()));
        entity.setMapUrl(normalizeGoogleMapsUrl(req.mapUrl()));
        entity.setResponsibilitiesText(StringListCodec.encode(req.responsibilities()));
        entity.setRequiredSkillsText(StringListCodec.encode(req.requiredSkills()));
        entity.setReadinessChecklistText(StringListCodec.encode(req.readinessChecklist()));
    }

    private static final Pattern TELEGRAM_HANDLE_PATTERN = Pattern.compile("^[A-Za-z0-9_+/]{3,64}(?:\\?[A-Za-z0-9_=&+-]+)?$");

    private static String normalizeTelegramUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("@")) {
            String handle = trimmed.substring(1);
            if (!handle.matches("^[A-Za-z0-9_]{3,64}$")) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "INVALID_TELEGRAM_LINK",
                        "Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr)."
                );
            }
            return "https://t.me/" + handle;
        }

        String candidate = trimmed;
        if (!candidate.toLowerCase(Locale.ROOT).startsWith("http://")
                && !candidate.toLowerCase(Locale.ROOT).startsWith("https://")) {
            candidate = "https://" + candidate;
        }

        URI uri;
        try {
            uri = URI.create(candidate);
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_TELEGRAM_LINK",
                    "Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr)."
            );
        }

        String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
        boolean isTelegramHost = "t.me".equals(host)
                || "www.t.me".equals(host)
                || "telegram.me".equals(host)
                || "www.telegram.me".equals(host);
        String rawPath = uri.getRawPath() != null ? uri.getRawPath().replaceFirst("^/+", "") : "";
        String pathWithQuery = uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()
                ? rawPath + "?" + uri.getRawQuery()
                : rawPath;

        if (!isTelegramHost || !TELEGRAM_HANDLE_PATTERN.matcher(pathWithQuery).matches()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_TELEGRAM_LINK",
                    "Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr)."
            );
        }

        return "https://t.me/" + pathWithQuery;
    }

    private static String normalizeGoogleMapsUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String candidate = raw.trim();
        if (candidate.matches(".*\\s+.*")) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_GOOGLE_MAPS_LINK",
                    "Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...)."
            );
        }
        if (!candidate.toLowerCase(Locale.ROOT).startsWith("http://")
                && !candidate.toLowerCase(Locale.ROOT).startsWith("https://")) {
            candidate = "https://" + candidate;
        }

        URI uri;
        try {
            uri = URI.create(candidate);
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_GOOGLE_MAPS_LINK",
                    "Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...)."
            );
        }

        String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
        String path = uri.getRawPath() != null ? uri.getRawPath() : "";

        boolean isShortMapHost = "maps.app.goo.gl".equals(host) && path.length() > 1;
        boolean isLegacyGooGl = "goo.gl".equals(host) && path.startsWith("/maps/");
        boolean isMapsSubdomain = (host.equals("maps.google.com") || host.startsWith("maps.google.com."));
        boolean isGoogleMapsPath = (host.equals("google.com")
                || host.equals("www.google.com")
                || host.startsWith("google.com.")
                || host.startsWith("www.google.com."))
                && path.startsWith("/maps");

        if (!isShortMapHost && !isLegacyGooGl && !isMapsSubdomain && !isGoogleMapsPath) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_GOOGLE_MAPS_LINK",
                    "Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...)."
            );
        }

        return candidate.startsWith("http://") ? "https://" + candidate.substring(7) : candidate;
    }

    private void syncOpenRolesCount(CompanyEntity company) {
        long activeCount = opportunityRepository.countByCompanyIdAndStatus(company.getId(), OpportunityStatus.PUBLISHED);
        company.setOpenRolesCount((int) activeCount);
        companyRepository.save(company);
    }
}
