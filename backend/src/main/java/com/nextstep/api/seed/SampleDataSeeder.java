package com.nextstep.api.seed;

import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import com.nextstep.api.company.VerificationStatus;
import com.nextstep.api.identity.UserEntity;
import com.nextstep.api.identity.UserRepository;
import com.nextstep.api.identity.UserRole;
import com.nextstep.api.identity.UserStatus;
import com.nextstep.api.opportunity.OpportunityEntity;
import com.nextstep.api.opportunity.OpportunityRepository;
import com.nextstep.api.opportunity.OpportunityStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class SampleDataSeeder implements ApplicationRunner {

    private final CompanyRepository companyRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;
    private final String devAdminEmail;
    private final String devAdminPassword;

    public SampleDataSeeder(
            CompanyRepository companyRepository,
            OpportunityRepository opportunityRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${nextstep.seed.enabled:true}") boolean seedEnabled,
            @Value("${NEXTSTEP_DEV_ADMIN_EMAIL:}") String devAdminEmail,
            @Value("${NEXTSTEP_DEV_ADMIN_PASSWORD:}") String devAdminPassword
    ) {
        this.companyRepository = companyRepository;
        this.opportunityRepository = opportunityRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
        this.devAdminEmail = devAdminEmail;
        this.devAdminPassword = devAdminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            return;
        }
        seedOptionalEnvAdmin();
        if (companyRepository.count() == 0 && opportunityRepository.count() == 0) {
            seedSampleCatalog();
        }
    }

    private void seedOptionalEnvAdmin() {
        if (devAdminEmail == null || devAdminEmail.isBlank() || devAdminPassword == null || devAdminPassword.length() < 8) {
            return;
        }
        String normalized = devAdminEmail.trim().toLowerCase(Locale.ROOT);
        var existingOpt = userRepository.findByEmailIgnoreCase(normalized);
        if (existingOpt.isPresent()) {
            UserEntity existing = existingOpt.get();
            if (existing.getRole() == UserRole.ADMIN
                    && !passwordEncoder.matches(devAdminPassword, existing.getPasswordHash())) {
                existing.setPasswordHash(passwordEncoder.encode(devAdminPassword));
                existing.setUpdatedAt(Instant.now());
                userRepository.save(existing);
            }
            return;
        }
        Instant now = Instant.now();
        UserEntity admin = new UserEntity();
        admin.setId(UUID.randomUUID().toString());
        admin.setEmail(normalized);
        admin.setPasswordHash(passwordEncoder.encode(devAdminPassword));
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        userRepository.save(admin);
    }

    private void seedSampleCatalog() {
        Instant now = Instant.now();

        companyRepository.saveAll(List.of(
                company(
                        "comp-mekong-labs",
                        "Mekong Digital Labs",
                        "mekong-digital-labs",
                        "Software & Cloud Services",
                        "Phnom Penh",
                        "45–80 employees",
                        "Illustrative product engineering team building web and payment tooling with structured mentorship for junior engineers.",
                        List.of("Business registration reviewed", "Official company domain verified", "Transparent salary & internship policy"),
                        2,
                        now
                ),
                company(
                        "comp-tonle-commerce",
                        "Tonle Commerce",
                        "tonle-commerce",
                        "Retail Technology",
                        "Phnom Penh",
                        "80–150 employees",
                        "Illustrative digital marketplace team connecting local merchants across Cambodia with inventory and logistics software.",
                        List.of("Business registration reviewed", "Verified HR contact channel", "Clear interview timeline commitment"),
                        2,
                        now
                ),
                company(
                        "comp-khemera-studio",
                        "Khemera Design Studio",
                        "khemera-design-studio",
                        "Product Design & Media",
                        "Siem Reap · Hybrid",
                        "15–35 employees",
                        "Illustrative user experience and brand consultancy offering portfolio-first internships for university design students.",
                        List.of("Business registration reviewed", "Paid internship standard confirmed", "Anti-scam & zero-fee pledge signed"),
                        1,
                        now
                ),
                company(
                        "comp-bayon-advisory",
                        "Bayon Advisory Group",
                        "bayon-advisory",
                        "Finance & Operations",
                        "Phnom Penh",
                        "30–60 employees",
                        "Illustrative accounting and business operations firm helping SMEs standardize reporting and compliance.",
                        List.of("Business registration reviewed", "Official company domain verified", "Structured onboarding plan provided"),
                        1,
                        now
                )
        ));

        opportunityRepository.saveAll(List.of(
                opportunity(
                        "opp-101",
                        "comp-mekong-labs",
                        "Junior Backend Developer (Java / Spring)",
                        "Full-time",
                        "Entry-level",
                        "Phnom Penh",
                        "Hybrid",
                        "$550 – $850 / mo",
                        550,
                        850,
                        "Build REST APIs, write database migrations, and pair with senior engineers on core platform modules.",
                        List.of("Implement clean API endpoints and validation rules", "Write unit and integration tests for backend services", "Collaborate with frontend engineers on API contracts"),
                        List.of("Java 21", "Spring Boot", "PostgreSQL", "Git"),
                        List.of("1 REST API project with database persistence", "Basic SQL joins and indexing understanding", "Familiarity with Git pull requests"),
                        true,
                        now
                ),
                opportunity(
                        "opp-102",
                        "comp-mekong-labs",
                        "Frontend Engineering Intern (Vue & TypeScript)",
                        "Internship",
                        "Student / Intern",
                        "Phnom Penh",
                        "On-site",
                        "$180 – $280 / mo stipend",
                        180,
                        280,
                        "Join a 12-week mentored internship building accessible web components and learning modern frontend tooling.",
                        List.of("Build responsive Vue 3 UI components from specs", "Work with REST APIs and Pinia state modules", "Participate in weekly code reviews and sprint demos"),
                        List.of("Vue 3", "TypeScript", "Tailwind CSS", "HTML / CSS"),
                        List.of("Year 3–4 CS or IT student or recent graduate", "1 responsive web project on GitHub", "Willingness to learn TypeScript conventions"),
                        true,
                        now.minusSeconds(60)
                ),
                opportunity(
                        "opp-103",
                        "comp-tonle-commerce",
                        "Product Operations Associate",
                        "Full-time",
                        "Entry-level",
                        "Phnom Penh",
                        "On-site",
                        "$450 – $650 / mo",
                        450,
                        650,
                        "Support merchant onboarding, track product quality metrics, and coordinate cross-functional operations.",
                        List.of("Review merchant onboarding checklists and documentation", "Track weekly fulfillment KPIs using spreadsheets and dashboards", "Escalate UX bottlenecks to the product engineering team"),
                        List.of("Excel / Sheets", "SQL Basics", "Khmer & English", "Operations"),
                        List.of("Strong written communication in Khmer and English", "Comfortable analyzing structured data tables", "Any campus club or retail coordination experience"),
                        true,
                        now.minusSeconds(120)
                ),
                opportunity(
                        "opp-104",
                        "comp-khemera-studio",
                        "UI/UX Design Intern",
                        "Internship",
                        "Student / Intern",
                        "Siem Reap",
                        "Hybrid",
                        "$150 – $250 / mo stipend",
                        150,
                        250,
                        "Work alongside product designers on wireframes, design systems, and usability testing for local SME apps.",
                        List.of("Create clean mobile and desktop wireframes in Figma", "Document reusable UI spacing and typography tokens", "Observe user feedback interviews and summarize notes"),
                        List.of("Figma", "Wireframing", "Design Systems", "User Research"),
                        List.of("2–3 class or self-initiated UI mockups in Figma", "Interest in accessible typography and mobile UX", "Open to constructive design critiques"),
                        false,
                        now.minusSeconds(180)
                ),
                opportunity(
                        "opp-105",
                        "comp-bayon-advisory",
                        "Junior Financial Analyst",
                        "Full-time",
                        "Entry-level",
                        "Phnom Penh",
                        "On-site",
                        "$480 – $700 / mo",
                        480,
                        700,
                        "Assist SME clients with monthly financial statements, cash-flow forecasting, and audit preparation.",
                        List.of("Reconcile monthly ledgers and expense summaries", "Prepare structured Excel templates for client reviews", "Support senior advisors during quarterly compliance checks"),
                        List.of("Accounting", "Financial Modeling", "Excel", "Reporting"),
                        List.of("Bachelor degree in Finance, Accounting, or Economics", "Understanding of Cambodian tax & SME bookkeeping basics", "Sample spreadsheet exercise during interview"),
                        false,
                        now.minusSeconds(240)
                ),
                opportunity(
                        "opp-106",
                        "comp-tonle-commerce",
                        "Quality Assurance & Testing Trainee",
                        "Part-time",
                        "Student / Intern",
                        "Battambang",
                        "Remote",
                        "$200 – $300 / mo",
                        200,
                        300,
                        "Learn structured software testing by writing test cases, verifying mobile flows, and documenting clear bug reports.",
                        List.of("Execute regression checklists before weekly releases", "Write reproducible bug reports with screenshots", "Verify responsive layouts across mobile and desktop"),
                        List.of("QA Testing", "Bug Reporting", "Web Basics", "Attention to Detail"),
                        List.of("Reliable internet connection for remote standups", "Curiosity about how web applications work", "Sample bug report assignment completed cleanly"),
                        false,
                        now.minusSeconds(300)
                )
        ));
    }

    private CompanyEntity company(
            String id,
            String name,
            String slug,
            String industry,
            String location,
            String size,
            String description,
            List<String> checks,
            int openRolesCount,
            Instant createdAt
    ) {
        CompanyEntity entity = new CompanyEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setSlug(slug);
        entity.setIndustry(industry);
        entity.setLocation(location);
        entity.setSize(size);
        entity.setDescription(description);
        entity.setVerificationStatus(VerificationStatus.VERIFIED);
        entity.setVerificationChecksText(StringListCodec.encode(checks));
        entity.setOpenRolesCount(openRolesCount);
        entity.setSample(true);
        entity.setCreatedAt(createdAt);
        return entity;
    }

    private OpportunityEntity opportunity(
            String id,
            String companyId,
            String title,
            String type,
            String experienceLevel,
            String location,
            String workMode,
            String salaryRange,
            int salaryMin,
            int salaryMax,
            String summary,
            List<String> responsibilities,
            List<String> skills,
            List<String> checklist,
            boolean featured,
            Instant createdAt
    ) {
        OpportunityEntity entity = new OpportunityEntity();
        entity.setId(id);
        entity.setCompanyId(companyId);
        entity.setTitle(title);
        entity.setType(type);
        entity.setExperienceLevel(experienceLevel);
        entity.setLocation(location);
        entity.setWorkMode(workMode);
        entity.setSalaryRange(salaryRange);
        entity.setSalaryMin(salaryMin);
        entity.setSalaryMax(salaryMax);
        entity.setStatus(OpportunityStatus.PUBLISHED);
        entity.setDeadline("Sample · Rolling preview");
        entity.setPostedLabel("Sample listing");
        entity.setSummary(summary);
        entity.setResponsibilitiesText(StringListCodec.encode(responsibilities));
        entity.setRequiredSkillsText(StringListCodec.encode(skills));
        entity.setReadinessChecklistText(StringListCodec.encode(checklist));
        entity.setFeatured(featured);
        entity.setSample(true);
        entity.setCreatedAt(createdAt);
        return entity;
    }
}
