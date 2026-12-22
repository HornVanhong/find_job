package com.nextstep.api.document;

import com.nextstep.api.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class DocumentStorageService {
    public static final long MAX_CV_BYTES = 5L * 1024 * 1024;
    public static final long MAX_LOGO_BYTES = 2L * 1024 * 1024;

    public record StoredImage(String storageKey, String mimeType, long sizeBytes) {
    }

    private final Path storageRoot;
    private final DocumentRepository documentRepository;

    public DocumentStorageService(
            @Value("${nextstep.storage.documents-dir:./storage/documents}") String storageDir,
            DocumentRepository documentRepository
    ) throws IOException {
        this.storageRoot = Paths.get(storageDir).toAbsolutePath().normalize();
        Files.createDirectories(this.storageRoot);
        this.documentRepository = documentRepository;
    }

    @Transactional
    public DocumentEntity storeCv(String ownerUserId, MultipartFile file, boolean setAsPrimary) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "Please attach a non-empty CV file.");
        }
        if (file.getSize() > MAX_CV_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_TOO_LARGE", "CV file must be 5 MB or smaller.");
        }

        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "candidate-cv.pdf";
        String cleanName = sanitizeFilename(rawName);
        String ext = extractExtension(cleanName);

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILE_READ_FAILED", "Could not read uploaded file.");
        }

        String normalizedMime = validateFormatAndResolveMime(ext, bytes);

        if (setAsPrimary) {
            List<DocumentEntity> existing = documentRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId);
            for (DocumentEntity item : existing) {
                if (item.isPrimaryCv()) {
                    item.setPrimaryCv(false);
                    documentRepository.save(item);
                }
            }
        }

        String docId = "doc-" + UUID.randomUUID().toString().substring(0, 12);
        String storageKey = ownerUserId + "/" + docId + ext;
        Path targetPath = resolveSafePath(storageKey);

        try {
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, bytes);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_WRITE_FAILED", "Failed to store CV securely.");
        }

        DocumentEntity entity = new DocumentEntity();
        entity.setId(docId);
        entity.setOwnerUserId(ownerUserId);
        entity.setStorageKey(storageKey);
        entity.setOriginalName(cleanName);
        entity.setMimeType(normalizedMime);
        entity.setSizeBytes(bytes.length);
        entity.setPrimaryCv(setAsPrimary);
        entity.setCreatedAt(Instant.now());
        return documentRepository.save(entity);
    }

    public Resource loadDocumentResource(DocumentEntity doc) {
        try {
            Path resolved = resolveSafePath(doc.getStorageKey());
            Resource resource = new UrlResource(resolved.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "DOCUMENT_FILE_MISSING", "Stored CV file is unavailable.");
            }
            return resource;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "DOCUMENT_LOAD_FAILED", "Failed to read stored document.");
        }
    }

    @Transactional
    public void deleteDocument(DocumentEntity doc) {
        deleteStoredFile(doc.getStorageKey());
        documentRepository.delete(doc);
    }

    public StoredImage storeCompanyLogo(String companyId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "Please choose an image file to upload.");
        }
        if (file.getSize() > MAX_LOGO_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_TOO_LARGE", "Company image must be 2 MB or smaller.");
        }

        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "company-logo.png";
        String cleanName = sanitizeFilename(rawName);
        String ext = extractImageExtension(cleanName);

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILE_READ_FAILED", "Could not read uploaded image.");
        }

        String normalizedMime = validateImageAndResolveMime(ext, bytes);
        String canonicalExt = "image/png".equals(normalizedMime)
                ? ".png"
                : "image/webp".equals(normalizedMime) ? ".webp" : ".jpg";

        String logoId = UUID.randomUUID().toString().substring(0, 12);
        String storageKey = "company-logos/" + companyId + "/logo-" + logoId + canonicalExt;
        Path targetPath = resolveSafePath(storageKey);

        try {
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, bytes);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_WRITE_FAILED", "Failed to store company image.");
        }

        return new StoredImage(storageKey, normalizedMime, bytes.length);
    }

    public Resource loadRawResource(String storageKey) {
        try {
            Path resolved = resolveSafePath(storageKey);
            Resource resource = new UrlResource(resolved.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "IMAGE_FILE_MISSING", "Stored company image is unavailable.");
            }
            return resource;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGE_LOAD_FAILED", "Failed to read stored company image.");
        }
    }

    public void deleteStoredFile(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }
        try {
            Path resolved = resolveSafePath(storageKey);
            Files.deleteIfExists(resolved);
        } catch (IOException ignored) {
            // Keep metadata cleanup resilient if file was already pruned
        }
    }

    private Path resolveSafePath(String storageKey) {
        Path resolved = storageRoot.resolve(storageKey).normalize();
        if (!resolved.startsWith(storageRoot)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "INVALID_STORAGE_PATH", "Invalid document path.");
        }
        return resolved;
    }

    private static String sanitizeFilename(String raw) {
        String base = Paths.get(raw).getFileName().toString().trim();
        String safe = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return safe.isEmpty() ? "candidate-cv.pdf" : safe;
    }

    private static String extractExtension(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) return ".pdf";
        if (lower.endsWith(".docx")) return ".docx";
        if (lower.endsWith(".doc")) return ".doc";
        throw new ApiException(HttpStatus.BAD_REQUEST, "UNSUPPORTED_FILE_TYPE", "Only PDF, DOC, and DOCX files are accepted.");
    }

    private static String validateFormatAndResolveMime(String ext, byte[] bytes) {
        if (".pdf".equals(ext)) {
            if (bytes.length < 5 || !"%PDF-".equals(new String(bytes, 0, 5, StandardCharsets.US_ASCII))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PDF_CONTENT", "Uploaded file is not a valid PDF document.");
            }
            return "application/pdf";
        }
        if (".docx".equals(ext)) {
            boolean isZip = bytes.length >= 2 && bytes[0] == 0x50 && bytes[1] == 0x4B;
            if (!isZip) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DOCX_CONTENT", "Uploaded file is not a valid DOCX document.");
            }
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        boolean isOle2 = bytes.length >= 4
                && (bytes[0] & 0xFF) == 0xD0
                && (bytes[1] & 0xFF) == 0xCF
                && (bytes[2] & 0xFF) == 0x11
                && (bytes[3] & 0xFF) == 0xE0;
        if (!isOle2) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DOC_CONTENT", "Uploaded file is not a valid DOC document.");
        }
        return "application/msword";
    }

    private static String extractImageExtension(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) return ".png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ".jpg";
        if (lower.endsWith(".webp")) return ".webp";
        throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "UNSUPPORTED_IMAGE_TYPE",
                "Only PNG, JPG, and WebP company images are accepted."
        );
    }

    private static String validateImageAndResolveMime(String ext, byte[] bytes) {
        if (".png".equals(ext)) {
            boolean isPng = bytes.length >= 8
                    && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 0x50
                    && bytes[2] == 0x4E
                    && bytes[3] == 0x47
                    && bytes[4] == 0x0D
                    && bytes[5] == 0x0A
                    && bytes[6] == 0x1A
                    && bytes[7] == 0x0A;
            if (!isPng) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE_CONTENT", "Uploaded file is not a valid PNG image.");
            }
            return "image/png";
        }
        if (".jpg".equals(ext)) {
            boolean isJpeg = bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            if (!isJpeg) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE_CONTENT", "Uploaded file is not a valid JPEG image.");
            }
            return "image/jpeg";
        }
        boolean isWebp = bytes.length >= 12
                && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
        if (!isWebp) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE_CONTENT", "Uploaded file is not a valid WebP image.");
        }
        return "image/webp";
    }
}
