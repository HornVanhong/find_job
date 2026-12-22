package com.nextstep.api.candidate;

import com.nextstep.api.identity.CurrentUserHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/candidate/profile")
public class CandidateProfileController {

    private final CandidateProfileRepository profileRepository;

    public CandidateProfileController(CandidateProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public record ProfileResponse(
            String userId,
            String fullName,
            String phone,
            String location,
            String headline,
            String summary,
            String portfolioUrl
    ) {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 160) String fullName,
            @Size(max = 40) String phone,
            @Size(max = 120) String location,
            @Size(max = 200) String headline,
            @Size(max = 2000) String summary,
            @Size(max = 500) String portfolioUrl
    ) {
    }

    @GetMapping
    public ProfileResponse getProfile() {
        var user = CurrentUserHelper.requireCurrentUser();
        CandidateProfileEntity entity = profileRepository.findById(user.id()).orElseGet(() -> {
            CandidateProfileEntity fresh = new CandidateProfileEntity();
            fresh.setUserId(user.id());
            fresh.setFullName(user.email());
            return fresh;
        });
        return toResponse(entity);
    }

    @PutMapping
    public ProfileResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        var user = CurrentUserHelper.requireCurrentUser();
        CandidateProfileEntity entity = profileRepository.findById(user.id()).orElseGet(() -> {
            CandidateProfileEntity fresh = new CandidateProfileEntity();
            fresh.setUserId(user.id());
            return fresh;
        });
        entity.setFullName(request.fullName().trim());
        entity.setPhone(trimOrNull(request.phone()));
        entity.setLocation(trimOrNull(request.location()));
        entity.setHeadline(trimOrNull(request.headline()));
        entity.setSummary(trimOrNull(request.summary()));
        entity.setPortfolioUrl(trimOrNull(request.portfolioUrl()));
        return toResponse(profileRepository.save(entity));
    }

    private static ProfileResponse toResponse(CandidateProfileEntity entity) {
        return new ProfileResponse(
                entity.getUserId(),
                entity.getFullName(),
                entity.getPhone(),
                entity.getLocation(),
                entity.getHeadline(),
                entity.getSummary(),
                entity.getPortfolioUrl()
        );
    }

    private static String trimOrNull(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        return val.trim();
    }
}
