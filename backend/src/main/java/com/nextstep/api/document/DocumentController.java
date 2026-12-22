package com.nextstep.api.document;

import com.nextstep.api.application.ApplicationEntity;
import com.nextstep.api.application.ApplicationRepository;
import com.nextstep.api.common.ApiException;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.identity.CurrentUserHelper;
import com.nextstep.api.identity.UserRole;
import com.nextstep.api.opportunity.OpportunityRepository;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class DocumentController {

    private final DocumentStorageService storageService;
    private final DocumentRepository documentRepository;
    private final ApplicationRepository applicationRepository;
    private final OpportunityRepository opportunityRepository;
    private final CompanyRepository companyRepository;

    public DocumentController(
            DocumentStorageService storageService,
            DocumentRepository documentRepository,
            ApplicationRepository applicationRepository,
            OpportunityRepository opportunityRepository,
            CompanyRepository companyRepository
    ) {
        this.storageService = storageService;
        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
        this.opportunityRepository = opportunityRepository;
        this.companyRepository = companyRepository;
    }

    public record DocumentResponse(
            String id,
            String originalName,
            String mimeType,
            long sizeBytes,
            boolean primaryCv,
            Instant createdAt,
            String contentUrl
    ) {
        public static DocumentResponse from(DocumentEntity entity) {
            return new DocumentResponse(
                    entity.getId(),
                    entity.getOriginalName(),
                    entity.getMimeType(),
                    entity.getSizeBytes(),
                    entity.isPrimaryCv(),
                    entity.getCreatedAt(),
                    "/api/v1/documents/" + entity.getId() + "/content"
            );
        }
    }

    @PostMapping("/candidate/documents/cv")
    public ResponseEntity<DocumentResponse> uploadPrimaryCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "primary", defaultValue = "true") boolean primary
    ) {
        var user = CurrentUserHelper.requireCurrentUser();
        DocumentEntity saved = storageService.storeCv(user.id(), file, primary);
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(saved));
    }

    @GetMapping("/candidate/documents/cv")
    public ResponseEntity<DocumentResponse> getPrimaryCv() {
        var user = CurrentUserHelper.requireCurrentUser();
        return documentRepository.findFirstByOwnerUserIdAndIsPrimaryCvTrueOrderByCreatedAtDesc(user.id())
                .map(doc -> ResponseEntity.ok(DocumentResponse.from(doc)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/candidate/documents")
    public List<DocumentResponse> listMyDocuments() {
        var user = CurrentUserHelper.requireCurrentUser();
        return documentRepository.findByOwnerUserIdOrderByCreatedAtDesc(user.id())
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @DeleteMapping("/candidate/documents/{id}")
    public ResponseEntity<Void> deleteOrUnpinCv(@PathVariable String id) {
        var user = CurrentUserHelper.requireCurrentUser();
        DocumentEntity doc = documentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DOCUMENT_NOT_FOUND", "Document not found."));
        if (!doc.getOwnerUserId().equals(user.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You cannot modify another user's document.");
        }
        if (applicationRepository.existsByCvDocumentId(doc.getId())) {
            doc.setPrimaryCv(false);
            documentRepository.save(doc);
            return ResponseEntity.noContent().build();
        }
        storageService.deleteDocument(doc);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/documents/{id}/content")
    public ResponseEntity<Resource> downloadOrPreview(@PathVariable String id) {
        var user = CurrentUserHelper.requireCurrentUser();
        DocumentEntity doc = documentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DOCUMENT_NOT_FOUND", "Document not found."));

        boolean isOwner = doc.getOwnerUserId().equals(user.id());
        boolean isAdmin = user.role() == UserRole.ADMIN;
        boolean isAuthorizedEmployer = user.role() == UserRole.EMPLOYER && employerCanViewCv(user.id(), doc.getId());

        if (!isOwner && !isAdmin && !isAuthorizedEmployer) {
            throw new ApiException(HttpStatus.FORBIDDEN, "DOCUMENT_ACCESS_DENIED", "You are not authorized to access this CV document.");
        }

        Resource resource = storageService.loadDocumentResource(doc);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(doc.getOriginalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .contentType(MediaType.parseMediaType(doc.getMimeType()))
                .contentLength(doc.getSizeBytes())
                .body(resource);
    }

    private boolean employerCanViewCv(String employerUserId, String documentId) {
        var companyOpt = companyRepository.findByOwnerUserId(employerUserId);
        if (companyOpt.isEmpty()) {
            return false;
        }
        String companyId = companyOpt.get().getId();
        List<ApplicationEntity> apps = applicationRepository.findByCvDocumentId(documentId);
        return apps.stream()
                .anyMatch(app -> opportunityRepository.findById(app.getOpportunityId())
                        .map(opp -> companyId.equals(opp.getCompanyId()))
                        .orElse(false));
    }
}
