package com.nextstep.api.identity;

import com.nextstep.api.candidate.CandidateProfileEntity;
import com.nextstep.api.candidate.CandidateProfileRepository;
import com.nextstep.api.common.ApiException;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.company.VerificationStatus;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final String cookieName;
    private final boolean cookieSecure;
    private final long expirationSeconds;

    public AuthController(
            UserRepository userRepository,
            CandidateProfileRepository candidateProfileRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            @Value("${nextstep.security.cookie-name:nextstep_session}") String cookieName,
            @Value("${nextstep.security.cookie-secure:false}") boolean cookieSecure,
            @Value("${nextstep.security.jwt-expiration-seconds:86400}") long expirationSeconds
    ) {
        this.userRepository = userRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
        this.expirationSeconds = expirationSeconds;
    }

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull UserRole role,
            @Size(max = 160) String fullName,
            @Size(max = 40) String phone,
            @Size(max = 120) String location,
            @Size(max = 180) String companyName,
            @Size(max = 140) String industry
    ) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {
    }

    public record AuthUserResponse(
            String id,
            String email,
            UserRole role,
            String fullName,
            String companyId,
            String companyName
    ) {
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AuthUserResponse register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response
    ) {
        if (request.role() == UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN_SELF_REGISTER_FORBIDDEN", "Administrator accounts cannot self-register.");
        }
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "An account with this email already exists.");
        }

        Instant now = Instant.now();
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID().toString());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userRepository.save(user);

        String displayName = request.fullName() != null && !request.fullName().isBlank()
                ? request.fullName().trim()
                : normalizedEmail.split("@")[0];

        String companyId = null;
        String companyName = null;

        if (request.role() == UserRole.CANDIDATE) {
            CandidateProfileEntity profile = new CandidateProfileEntity();
            profile.setUserId(user.getId());
            profile.setFullName(displayName);
            profile.setPhone(request.phone() != null ? request.phone().trim() : null);
            profile.setLocation(request.location() != null && !request.location().isBlank() ? request.location().trim() : "Phnom Penh");
            candidateProfileRepository.save(profile);
        } else if (request.role() == UserRole.EMPLOYER && request.companyName() != null && !request.companyName().isBlank()) {
            CompanyEntity company = new CompanyEntity();
            company.setId("comp-" + UUID.randomUUID().toString().substring(0, 8));
            company.setOwnerUserId(user.getId());
            company.setName(request.companyName().trim());
            company.setSlug(generateUniqueCompanySlug(request.companyName().trim()));
            company.setIndustry(request.industry() != null && !request.industry().isBlank()
                    ? request.industry().trim()
                    : "Technology & Services");
            company.setLocation(request.location() != null && !request.location().isBlank()
                    ? request.location().trim()
                    : "Phnom Penh");
            company.setSize("10–50 employees");
            company.setDescription("Registered NextStep Cambodia employer workspace awaiting verification.");
            company.setVerificationStatus(VerificationStatus.PENDING);
            company.setVerificationChecksText("Pending admin verification");
            company.setOpenRolesCount(0);
            company.setSample(false);
            company.setCreatedAt(now);
            companyRepository.save(company);
            companyId = company.getId();
            companyName = company.getName();
        }

        setSessionCookie(response, jwtTokenService.createToken(user), expirationSeconds);
        return new AuthUserResponse(user.getId(), user.getEmail(), user.getRole(), displayName, companyId, companyName);
    }

    @PostMapping("/login")
    public AuthUserResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        UserEntity user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password."));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "This account is currently suspended.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password.");
        }

        setSessionCookie(response, jwtTokenService.createToken(user), expirationSeconds);
        return buildAuthUserResponse(user);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletResponse response) {
        setSessionCookie(response, "", 0);
    }

    @GetMapping("/me")
    public AuthUserResponse me() {
        AuthUserPrincipal principal = CurrentUserHelper.requireCurrentUser();
        UserEntity user = userRepository.findById(principal.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Session expired."));
        return buildAuthUserResponse(user);
    }

    private AuthUserResponse buildAuthUserResponse(UserEntity user) {
        String fullName = user.getEmail().split("@")[0];
        String companyId = null;
        String companyName = null;
        if (user.getRole() == UserRole.CANDIDATE) {
            fullName = candidateProfileRepository.findById(user.getId())
                    .map(CandidateProfileEntity::getFullName)
                    .orElse(fullName);
        } else if (user.getRole() == UserRole.EMPLOYER) {
            var companyOpt = companyRepository.findByOwnerUserId(user.getId());
            if (companyOpt.isPresent()) {
                companyId = companyOpt.get().getId();
                companyName = companyOpt.get().getName();
                fullName = companyName;
            }
        } else if (user.getRole() == UserRole.ADMIN) {
            fullName = "Platform Moderator";
        }
        return new AuthUserResponse(user.getId(), user.getEmail(), user.getRole(), fullName, companyId, companyName);
    }

    private void setSessionCookie(HttpServletResponse response, String token, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String generateUniqueCompanySlug(String name) {
        String base = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isEmpty()) base = "employer";
        String candidate = base;
        int suffix = 1;
        while (companyRepository.existsBySlugIgnoreCase(candidate)) {
            candidate = base + "-" + (++suffix);
        }
        return candidate;
    }
}
