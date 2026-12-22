package com.nextstep.api.company;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.document.DocumentStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {

    private final CompanyRepository companyRepository;
    private final DocumentStorageService storageService;

    public CompanyController(
            CompanyRepository companyRepository,
            DocumentStorageService storageService
    ) {
        this.companyRepository = companyRepository;
        this.storageService = storageService;
    }

    public record CompanyResponse(
            String id,
            String name,
            String slug,
            String industry,
            String location,
            String size,
            String verificationStatus,
            List<String> verificationChecks,
            String description,
            String website,
            int openRolesCount,
            boolean isSample,
            String logoUrl
    ) {
    }

    public static String resolveLogoUrl(CompanyEntity entity) {
        if (entity == null || entity.getLogoStorageKey() == null || entity.getLogoStorageKey().isBlank()) {
            return null;
        }
        String version = entity.getLogoUpdatedAt() != null
                ? "?v=" + entity.getLogoUpdatedAt().toEpochMilli()
                : "";
        return "/api/v1/companies/" + entity.getId() + "/logo" + version;
    }

    public static CompanyResponse toResponse(CompanyEntity entity) {
        return new CompanyResponse(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getIndustry(),
                entity.getLocation(),
                entity.getSize() != null ? entity.getSize() : "Not specified",
                entity.getVerificationStatus().name().toLowerCase(),
                StringListCodec.decode(entity.getVerificationChecksText()),
                entity.getDescription(),
                entity.getWebsite(),
                entity.getOpenRolesCount(),
                entity.isSample(),
                resolveLogoUrl(entity)
        );
    }

    @GetMapping
    public List<CompanyResponse> listCompanies() {
        return companyRepository.findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus.VERIFIED)
                .stream()
                .map(CompanyController::toResponse)
                .toList();
    }

    @GetMapping("/{id}/logo")
    public ResponseEntity<Resource> getCompanyLogo(@PathVariable String id) {
        CompanyEntity company = companyRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMPANY_LOGO_NOT_FOUND", "Company logo not found."));
        if (company.getLogoStorageKey() == null || company.getLogoStorageKey().isBlank()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COMPANY_LOGO_NOT_FOUND", "Company logo not found.");
        }
        Resource resource = storageService.loadRawResource(company.getLogoStorageKey());
        String mimeType = company.getLogoMimeType() != null ? company.getLogoMimeType() : MediaType.IMAGE_PNG_VALUE;
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(mimeType))
                .body(resource);
    }
}
