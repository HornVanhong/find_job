package com.nextstep.api.company;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.document.DocumentStorageService;
import com.nextstep.api.identity.CurrentUserHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employer/company")
public class EmployerCompanyController {

    private final CompanyRepository companyRepository;
    private final DocumentStorageService storageService;

    public EmployerCompanyController(
            CompanyRepository companyRepository,
            DocumentStorageService storageService
    ) {
        this.companyRepository = companyRepository;
        this.storageService = storageService;
    }

    public record UpsertCompanyRequest(
            @NotBlank @Size(min = 2, max = 180) String name,
            @NotBlank @Size(min = 2, max = 140) String industry,
            @NotBlank @Size(min = 2, max = 140) String location,
            @Size(max = 80) String size,
            @NotBlank @Size(min = 10, max = 2000) String description,
            @Size(max = 500) String website,
            List<String> verificationChecks
    ) {
    }

    @GetMapping
    public CompanyController.CompanyResponse getMyCompany() {
        var user = CurrentUserHelper.requireCurrentUser();
        CompanyEntity company = companyRepository.findByOwnerUserId(user.id())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "COMPANY_NOT_FOUND",
                        "Create your company profile before posting opportunities."
                ));
        return CompanyController.toResponse(company);
    }

    @PutMapping
    public CompanyController.CompanyResponse upsertCompany(@Valid @RequestBody UpsertCompanyRequest request) {
        var user = CurrentUserHelper.requireCurrentUser();
        CompanyEntity company = companyRepository.findByOwnerUserId(user.id()).orElseGet(() -> {
            CompanyEntity fresh = new CompanyEntity();
            fresh.setId("comp-" + UUID.randomUUID().toString().substring(0, 8));
            fresh.setOwnerUserId(user.id());
            fresh.setSlug(generateUniqueSlug(request.name()));
            fresh.setVerificationStatus(VerificationStatus.PENDING);
            fresh.setOpenRolesCount(0);
            fresh.setSample(false);
            fresh.setCreatedAt(Instant.now());
            return fresh;
        });

        company.setName(request.name().trim());
        company.setIndustry(request.industry().trim());
        company.setLocation(request.location().trim());
        company.setSize(request.size() != null && !request.size().isBlank() ? request.size().trim() : "10–50 employees");
        company.setDescription(request.description().trim());
        company.setWebsite(request.website() != null && !request.website().isBlank() ? request.website().trim() : null);

        List<String> checks = request.verificationChecks();
        if (checks == null || checks.isEmpty()) {
            checks = List.of("Verification review requested by employer");
        }
        company.setVerificationChecksText(StringListCodec.encode(checks));
        if (company.getVerificationStatus() == VerificationStatus.REJECTED) {
            company.setVerificationStatus(VerificationStatus.PENDING);
        }

        return CompanyController.toResponse(companyRepository.save(company));
    }

    @PostMapping("/logo")
    @Transactional
    public CompanyController.CompanyResponse uploadCompanyLogo(@RequestParam("file") MultipartFile file) {
        var user = CurrentUserHelper.requireCurrentUser();
        CompanyEntity company = companyRepository.findByOwnerUserId(user.id())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "COMPANY_NOT_FOUND",
                        "Create and save your company profile before uploading a company image."
                ));

        DocumentStorageService.StoredImage stored = storageService.storeCompanyLogo(company.getId(), file);
        String previousKey = company.getLogoStorageKey();
        company.setLogoStorageKey(stored.storageKey());
        company.setLogoMimeType(stored.mimeType());
        company.setLogoUpdatedAt(Instant.now());

        CompanyEntity saved = companyRepository.save(company);
        if (previousKey != null && !previousKey.equals(stored.storageKey())) {
            storageService.deleteStoredFile(previousKey);
        }
        return CompanyController.toResponse(saved);
    }

    @DeleteMapping("/logo")
    @Transactional
    public CompanyController.CompanyResponse removeCompanyLogo() {
        var user = CurrentUserHelper.requireCurrentUser();
        CompanyEntity company = companyRepository.findByOwnerUserId(user.id())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "COMPANY_NOT_FOUND",
                        "Company profile not found."
                ));

        String previousKey = company.getLogoStorageKey();
        company.setLogoStorageKey(null);
        company.setLogoMimeType(null);
        company.setLogoUpdatedAt(null);

        CompanyEntity saved = companyRepository.save(company);
        storageService.deleteStoredFile(previousKey);
        return CompanyController.toResponse(saved);
    }

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isEmpty()) {
            base = "employer";
        }
        String candidate = base;
        int suffix = 1;
        while (companyRepository.existsBySlugIgnoreCase(candidate)) {
            candidate = base + "-" + (++suffix);
        }
        return candidate;
    }
}
