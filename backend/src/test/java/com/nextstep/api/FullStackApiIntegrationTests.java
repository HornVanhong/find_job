package com.nextstep.api;

import com.nextstep.api.identity.UserEntity;
import com.nextstep.api.identity.UserRepository;
import com.nextstep.api.identity.UserRole;
import com.nextstep.api.identity.UserStatus;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FullStackApiIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void publicCatalogReturnsSeededSampleDataAndFilters() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/opportunities").param("q", "Vue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].id").value("opp-102"))
                .andExpect(jsonPath("$.items[0].isSample").value(true));

        mockMvc.perform(get("/api/v1/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='comp-mekong-labs')]").exists());
    }

    @Test
    void adminSelfRegistrationIsBlockedAndProtectedRoutesRequireAuth() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad@example.com\",\"password\":\"Password123!\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/candidate/applications"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/admin/metrics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endToEndCandidateEmployerAdminAndPrivateCvAuthorizationFlow() throws Exception {
        // 1. Seed an Admin account for test verification
        String adminEmail = "admin-" + UUID.randomUUID().toString().substring(0, 6) + "@nextstep.test";
        UserEntity admin = new UserEntity();
        admin.setId(UUID.randomUUID().toString());
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setCreatedAt(Instant.now());
        admin.setUpdatedAt(Instant.now());
        userRepository.save(admin);

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("Origin", "http://localhost:5174")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + adminEmail + "\",\"password\":\"WrongPassword123!\"}"))
                .andExpect(status().isUnauthorized());

        Cookie adminCookie = loginAndExtractCookie(adminEmail, "AdminPass123!");

        // 2. Register Employer & Candidate accounts
        String empEmail = "emp-" + UUID.randomUUID().toString().substring(0, 6) + "@nextstep.test";
        MvcResult empReg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + empEmail + "\",\"password\":\"Employer123!\",\"role\":\"EMPLOYER\",\"companyName\":\"Angkor Tech Co\",\"industry\":\"Software\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("EMPLOYER"))
                .andReturn();
        Cookie empCookie = empReg.getResponse().getCookie("nextstep_session");
        String companyId = String.valueOf(parseJson(empReg.getResponse().getContentAsString()).get("companyId"));

        String candEmail = "cand-" + UUID.randomUUID().toString().substring(0, 6) + "@nextstep.test";
        MvcResult candReg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + candEmail + "\",\"password\":\"Candidate123!\",\"role\":\"CANDIDATE\",\"fullName\":\"Sokha Dara\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CANDIDATE"))
                .andReturn();
        Cookie candCookie = candReg.getResponse().getCookie("nextstep_session");
        String candUserId = String.valueOf(parseJson(candReg.getResponse().getContentAsString()).get("id"));

        // Role boundary checks
        mockMvc.perform(get("/api/v1/employer/opportunities").cookie(candCookie))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/metrics").cookie(empCookie))
                .andExpect(status().isForbidden());

        // 3. Admin verifies employer company & Employer uploads company logo
        mockMvc.perform(patch("/api/v1/admin/companies/" + companyId + "/verification")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verificationStatus\":\"VERIFIED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("verified"));

        byte[] validPngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
        MockMultipartFile svgLogo = new MockMultipartFile("file", "logo.svg", "image/svg+xml", "<svg></svg>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/employer/company/logo").file(svgLogo).cookie(empCookie))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_IMAGE_TYPE"));

        MockMultipartFile fakePng = new MockMultipartFile("file", "logo.png", "image/png", "not-a-png".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/employer/company/logo").file(fakePng).cookie(empCookie))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_IMAGE_CONTENT"));

        MockMultipartFile validPng = new MockMultipartFile("file", "angkor-logo.png", "image/png", validPngBytes);
        mockMvc.perform(multipart("/api/v1/employer/company/logo").file(validPng).cookie(candCookie))
                .andExpect(status().isForbidden());

        MvcResult logoUploadRes = mockMvc.perform(multipart("/api/v1/employer/company/logo").file(validPng).cookie(empCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logoUrl").isNotEmpty())
                .andReturn();
        String logoUrl = String.valueOf(parseJson(logoUploadRes.getResponse().getContentAsString()).get("logoUrl"));
        MvcResult logoDownloadRes = mockMvc.perform(get(logoUrl))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(logoDownloadRes.getResponse().getContentType()).isEqualTo("image/png");
        assertThat(logoDownloadRes.getResponse().getContentAsByteArray()).isEqualTo(validPngBytes);

        // 4. Reject non-Telegram URL, then Employer publishes new job with normalized Telegram link
        mockMvc.perform(post("/api/v1/employer/opportunities")
                        .cookie(empCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Junior QA Engineer",
                                  "summary":"Write automated Playwright and JUnit checks for Cambodia fintech platform.",
                                  "type":"Full-time",
                                  "experienceLevel":"Entry-level",
                                  "location":"Phnom Penh",
                                  "workMode":"Hybrid",
                                  "salaryRange":"$450 – $650 / mo",
                                  "salaryMin":450,
                                  "salaryMax":650,
                                  "deadline":"Open until filled",
                                  "telegramUrl":"https://evil.example/fake"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_TELEGRAM_LINK"));

        mockMvc.perform(post("/api/v1/employer/opportunities")
                        .cookie(empCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Junior QA Engineer",
                                  "summary":"Write automated Playwright and JUnit checks for Cambodia fintech platform.",
                                  "type":"Full-time",
                                  "experienceLevel":"Entry-level",
                                  "location":"Phnom Penh",
                                  "workMode":"Hybrid",
                                  "salaryRange":"$450 – $650 / mo",
                                  "salaryMin":450,
                                  "salaryMax":650,
                                  "deadline":"Open until filled",
                                  "mapUrl":"https://evil.example/maps"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_GOOGLE_MAPS_LINK"));

        MvcResult jobRes = mockMvc.perform(post("/api/v1/employer/opportunities")
                        .cookie(empCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Junior QA Engineer",
                                  "summary":"Write automated Playwright and JUnit checks for Cambodia fintech platform.",
                                  "type":"Full-time",
                                  "experienceLevel":"Entry-level",
                                  "location":"Phnom Penh",
                                  "workMode":"Hybrid",
                                  "salaryRange":"$450 – $650 / mo",
                                  "salaryMin":450,
                                  "salaryMax":650,
                                  "deadline":"Open until filled",
                                  "telegramUrl":"@angkor_hr",
                                  "mapUrl":"maps.app.goo.gl/PhnomPenhOffice",
                                  "responsibilities":["Build regression suite"],
                                  "requiredSkills":["Playwright","SQL"],
                                  "readinessChecklist":["1 QA project sample"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyVerified").value(true))
                .andExpect(jsonPath("$.companyLogoUrl").isNotEmpty())
                .andExpect(jsonPath("$.telegramUrl").value("https://t.me/angkor_hr"))
                .andExpect(jsonPath("$.mapUrl").value("https://maps.app.goo.gl/PhnomPenhOffice"))
                .andReturn();
        String newJobId = String.valueOf(parseJson(jobRes.getResponse().getContentAsString()).get("id"));

        // 5. Reject disguised executable uploaded as .pdf
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file",
                "bad.pdf",
                "application/pdf",
                "MZ_NOT_A_PDF".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/v1/candidate/documents/cv").file(fakePdf).cookie(candCookie))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PDF_CONTENT"));

        // 6. Upload valid PDF CV; verify private access before application
        byte[] validPdfBytes = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile validPdf = new MockMultipartFile("file", "sokha-cv.pdf", "application/pdf", validPdfBytes);
        MvcResult cvRes = mockMvc.perform(multipart("/api/v1/candidate/documents/cv").file(validPdf).cookie(candCookie))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalName").value("sokha-cv.pdf"))
                .andReturn();
        String docId = String.valueOf(parseJson(cvRes.getResponse().getContentAsString()).get("id"));

        // Employer cannot download candidate CV BEFORE candidate applies to employer's job
        mockMvc.perform(get("/api/v1/documents/" + docId + "/content").cookie(empCookie))
                .andExpect(status().isForbidden());

        // 7. Candidate saves and applies to employer's job, and duplicate apply is rejected
        mockMvc.perform(put("/api/v1/candidate/saved/" + newJobId).cookie(candCookie))
                .andExpect(status().isNoContent());

        String applyBody = """
                {
                  "opportunityId":"%s",
                  "cvDocumentId":"%s",
                  "fullName":"Sokha Dara",
                  "email":"%s",
                  "phone":"+855 12 345 678",
                  "location":"Phnom Penh",
                  "portfolioUrl":"https://github.com/sokha",
                  "coverLetter":"Excited to join Angkor Tech Co.",
                  "confirmedChecklistItems":["1 QA project sample"]
                }
                """.formatted(newJobId, docId, candEmail);

        MvcResult appRes = mockMvc.perform(post("/api/v1/candidate/applications")
                        .cookie(candCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn();
        String appId = String.valueOf(parseJson(appRes.getResponse().getContentAsString()).get("id"));

        mockMvc.perform(post("/api/v1/candidate/applications")
                        .cookie(candCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_APPLICATION"));

        // 8. Now Employer CAN download applicant's CV and advance application stage
        MvcResult cvDownload = mockMvc.perform(get("/api/v1/documents/" + docId + "/content").cookie(empCookie))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(cvDownload.getResponse().getContentAsByteArray()).isEqualTo(validPdfBytes);

        mockMvc.perform(patch("/api/v1/employer/applications/" + appId + "/status")
                        .cookie(empCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_REVIEW\",\"note\":\"Portfolio verified by engineering team.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_REVIEW"))
                .andExpect(jsonPath("$.events.length()").value(2));

        // 9. Candidate submits report & Admin resolves it
        MvcResult reportRes = mockMvc.perform(post("/api/v1/reports")
                        .cookie(candCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"opportunityId\":\"opp-101\",\"reason\":\"Verification question\",\"description\":\"Confirming sample notice clarity.\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String reportId = String.valueOf(parseJson(reportRes.getResponse().getContentAsString()).get("id"));

        mockMvc.perform(patch("/api/v1/admin/reports/" + reportId)
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"resolutionNote\":\"Marked clearly as Phase 1 sample.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // 10. Candidate withdraws & can re-apply cleanly
        mockMvc.perform(post("/api/v1/candidate/applications/" + appId + "/withdraw").cookie(candCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WITHDRAWN"));

        mockMvc.perform(post("/api/v1/candidate/applications")
                        .cookie(candCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyBody))
                .andExpect(status().isCreated());

        // 11. Employer removes company logo cleanly
        mockMvc.perform(delete("/api/v1/employer/company/logo").cookie(empCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logoUrl").doesNotExist());
        mockMvc.perform(get("/api/v1/companies/" + companyId + "/logo"))
                .andExpect(status().isNotFound());

        // 12. Admin moderates jobs & users (cannot self-suspend; suspending user invalidates active session)
        mockMvc.perform(patch("/api/v1/admin/opportunities/" + newJobId + "/featured")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"featured\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.featured").value(true));

        mockMvc.perform(get("/api/v1/admin/users").cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='" + candUserId + "')].passwordHash").doesNotExist());

        mockMvc.perform(patch("/api/v1/admin/users/" + admin.getId() + "/status")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CANNOT_SUSPEND_SELF"));

        mockMvc.perform(patch("/api/v1/admin/users/" + candUserId + "/status")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENDED"));

        mockMvc.perform(get("/api/v1/candidate/applications").cookie(candCookie))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/v1/admin/users/" + candUserId + "/status")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // 13. Employer updates and deletes owned opportunity (Candidate blocked with 403)
        mockMvc.perform(patch("/api/v1/employer/opportunities/" + newJobId)
                        .cookie(empCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Senior QA Automation Engineer",
                                  "summary":"Lead automated Playwright and JUnit checks for Cambodia fintech platform.",
                                  "type":"Full-time",
                                  "experienceLevel":"Mid-level",
                                  "location":"Phnom Penh",
                                  "workMode":"Remote",
                                  "salaryRange":"$700 – $1000 / mo",
                                  "salaryMin":700,
                                  "salaryMax":1000,
                                  "deadline":"Open until filled",
                                  "telegramUrl":"https://t.me/angkor_qa_hr",
                                  "mapUrl":"https://www.google.com/maps/place/Phnom+Penh",
                                  "responsibilities":["Build regression suite"],
                                  "requiredSkills":["Playwright","Java 21"],
                                  "readinessChecklist":["2 QA project samples"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Senior QA Automation Engineer"))
                .andExpect(jsonPath("$.telegramUrl").value("https://t.me/angkor_qa_hr"))
                .andExpect(jsonPath("$.mapUrl").value("https://www.google.com/maps/place/Phnom+Penh"));

        mockMvc.perform(delete("/api/v1/employer/opportunities/" + newJobId).cookie(candCookie))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/employer/opportunities/" + newJobId).cookie(empCookie))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/opportunities/" + newJobId))
                .andExpect(status().isNotFound());
    }

    private Cookie loginAndExtractCookie(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return result.getResponse().getCookie("nextstep_session");
    }

    private static Map<String, Object> parseJson(String json) {
        return JsonParserFactory.getJsonParser().parseMap(json);
    }
}
