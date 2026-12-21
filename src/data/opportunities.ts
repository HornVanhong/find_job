import type {
  CareerJourneyStage,
  CompanySummary,
  Opportunity,
  StudentPathway,
  TrustPillar,
} from '@/types/opportunity'

export const CAMBODIA_LOCATIONS = [
  'All locations',
  'Phnom Penh',
  'Siem Reap',
  'Battambang',
  'Hybrid',
  'Remote',
] as const

export const POPULAR_SEARCH_TERMS = [
  'Software Engineering',
  'UI/UX Design',
  'Internship',
  'Accounting & Finance',
  'Product Operations',
] as const

/**
 * Illustrative sample employers used strictly for MVP UI preview.
 * These are fictional placeholders and do not represent live organizations.
 */
export const SAMPLE_COMPANIES: CompanySummary[] = [
  {
    id: 'comp-mekong-labs',
    name: 'Mekong Digital Labs',
    slug: 'mekong-digital-labs',
    industry: 'Software & Cloud Services',
    location: 'Phnom Penh',
    size: '45–80 employees',
    verificationStatus: 'verified',
    verificationChecks: [
      'Business registration reviewed',
      'Official company domain verified',
      'Transparent salary & internship policy',
    ],
    description:
      'Illustrative product engineering team building web and payment tooling with structured mentorship for junior engineers.',
    openRolesCount: 2,
    isSample: true,
  },
  {
    id: 'comp-tonle-commerce',
    name: 'Tonle Commerce',
    slug: 'tonle-commerce',
    industry: 'Retail Technology',
    location: 'Phnom Penh',
    size: '80–150 employees',
    verificationStatus: 'verified',
    verificationChecks: [
      'Business registration reviewed',
      'Verified HR contact channel',
      'Clear interview timeline commitment',
    ],
    description:
      'Illustrative digital marketplace team connecting local merchants across Cambodia with inventory and logistics software.',
    openRolesCount: 2,
    isSample: true,
  },
  {
    id: 'comp-khemera-studio',
    name: 'Khemera Design Studio',
    slug: 'khemera-design-studio',
    industry: 'Product Design & Media',
    location: 'Siem Reap · Hybrid',
    size: '15–35 employees',
    verificationStatus: 'verified',
    verificationChecks: [
      'Business registration reviewed',
      'Paid internship standard confirmed',
      'Anti-scam & zero-fee pledge signed',
    ],
    description:
      'Illustrative user experience and brand consultancy offering portfolio-first internships for university design students.',
    openRolesCount: 1,
    isSample: true,
  },
  {
    id: 'comp-bayon-advisory',
    name: 'Bayon Advisory Group',
    slug: 'bayon-advisory',
    industry: 'Finance & Operations',
    location: 'Phnom Penh',
    size: '30–60 employees',
    verificationStatus: 'verified',
    verificationChecks: [
      'Business registration reviewed',
      'Official company domain verified',
      'Structured onboarding plan provided',
    ],
    description:
      'Illustrative accounting and business operations firm helping SMEs standardize reporting and compliance.',
    openRolesCount: 1,
    isSample: true,
  },
]

/**
 * Illustrative sample opportunities for frontend discovery and layout preview.
 * Clearly labeled in the UI as sample data—never presented as live vacancies.
 */
export const SAMPLE_OPPORTUNITIES: Opportunity[] = [
  {
    id: 'opp-101',
    title: 'Junior Backend Developer (Java / Spring)',
    companyId: 'comp-mekong-labs',
    companyName: 'Mekong Digital Labs',
    companyIndustry: 'Software & Cloud Services',
    companyVerified: true,
    location: 'Phnom Penh',
    workMode: 'Hybrid',
    type: 'Full-time',
    experienceLevel: 'Entry-level',
    salaryRange: '$550 – $850 / mo',
    deadline: 'Sample · Rolling preview',
    postedLabel: 'Sample listing',
    summary:
      'Build REST APIs, write database migrations, and pair with senior engineers on core platform modules.',
    responsibilities: [
      'Implement clean API endpoints and validation rules',
      'Write unit and integration tests for backend services',
      'Collaborate with frontend engineers on API contracts',
    ],
    requiredSkills: ['Java 21', 'Spring Boot', 'PostgreSQL', 'Git'],
    readinessChecklist: [
      '1 REST API project with database persistence',
      'Basic SQL joins and indexing understanding',
      'Familiarity with Git pull requests',
    ],
    featured: true,
    isSample: true,
  },
  {
    id: 'opp-102',
    title: 'Frontend Engineering Intern (Vue & TypeScript)',
    companyId: 'comp-mekong-labs',
    companyName: 'Mekong Digital Labs',
    companyIndustry: 'Software & Cloud Services',
    companyVerified: true,
    location: 'Phnom Penh',
    workMode: 'On-site',
    type: 'Internship',
    experienceLevel: 'Student / Intern',
    salaryRange: '$180 – $280 / mo stipend',
    deadline: 'Sample · Cohort preview',
    postedLabel: 'Sample listing',
    summary:
      'Join a 12-week mentored internship building accessible web components and learning modern TypeScript workflows.',
    responsibilities: [
      'Build reusable Vue 3 components from Figma specs',
      'Ensure responsive layouts across mobile and desktop',
      'Participate in weekly code reviews with mentors',
    ],
    requiredSkills: ['Vue 3', 'TypeScript', 'Tailwind CSS', 'HTML/CSS'],
    readinessChecklist: [
      '1–2 coursework or personal frontend projects',
      'Comfort with responsive CSS layouts',
      'Eagerness to receive structured code review',
    ],
    featured: true,
    isSample: true,
  },
  {
    id: 'opp-103',
    title: 'Product Operations Associate',
    companyId: 'comp-tonle-commerce',
    companyName: 'Tonle Commerce',
    companyIndustry: 'Retail Technology',
    companyVerified: true,
    location: 'Phnom Penh',
    workMode: 'On-site',
    type: 'Full-time',
    experienceLevel: 'Entry-level',
    salaryRange: '$450 – $650 / mo',
    deadline: 'Sample · Rolling preview',
    postedLabel: 'Sample listing',
    summary:
      'Support merchant onboarding, track product quality metrics, and coordinate operational improvements with engineering.',
    responsibilities: [
      'Audit merchant onboarding workflows and resolve friction',
      'Prepare weekly operations dashboards and issue summaries',
      'Document repeatable SOPs for support teams',
    ],
    requiredSkills: ['Excel / Sheets', 'SQL Basics', 'Khmer & English', 'Process Mapping'],
    readinessChecklist: [
      'Clear written communication in Khmer and English',
      'Comfort analyzing spreadsheets and operational metrics',
      'Structured problem-solving mindset',
    ],
    featured: true,
    isSample: true,
  },
  {
    id: 'opp-104',
    title: 'UI/UX Design Intern',
    companyId: 'comp-khemera-studio',
    companyName: 'Khemera Design Studio',
    companyIndustry: 'Product Design & Media',
    companyVerified: true,
    location: 'Siem Reap',
    workMode: 'Hybrid',
    type: 'Internship',
    experienceLevel: 'Student / Intern',
    salaryRange: '$150 – $250 / mo stipend',
    deadline: 'Sample · Cohort preview',
    postedLabel: 'Sample listing',
    summary:
      'Work alongside product designers on wireframes, design systems, and usability testing for local web applications.',
    responsibilities: [
      'Create component specs and interactive Figma prototypes',
      'Assist in candidate and user interview note synthesis',
      'Review accessibility contrast and typography hierarchy',
    ],
    requiredSkills: ['Figma', 'Wireframing', 'Design Systems', 'User Research'],
    readinessChecklist: [
      '2–3 Figma case studies or redesign exercises',
      'Basic understanding of layout grids and spacing',
      'Ability to explain design choices clearly',
    ],
    featured: true,
    isSample: true,
  },
  {
    id: 'opp-105',
    title: 'Junior Financial Analyst',
    companyId: 'comp-bayon-advisory',
    companyName: 'Bayon Advisory Group',
    companyIndustry: 'Finance & Operations',
    companyVerified: true,
    location: 'Phnom Penh',
    workMode: 'On-site',
    type: 'Full-time',
    experienceLevel: 'Entry-level',
    salaryRange: '$480 – $700 / mo',
    deadline: 'Sample · Rolling preview',
    postedLabel: 'Sample listing',
    summary:
      'Assist SME clients with monthly financial statements, cash-flow forecasting, and audit preparation.',
    responsibilities: [
      'Reconcile monthly ledgers and prepare variance reports',
      'Support senior analysts on budget modeling',
      'Maintain organized client documentation',
    ],
    requiredSkills: ['Accounting', 'Financial Modeling', 'Excel', 'Reporting'],
    readinessChecklist: [
      'Degree or final-year coursework in Finance or Accounting',
      'Accuracy with spreadsheet formulas and reconciliation',
      'Attention to confidentiality and deadlines',
    ],
    featured: false,
    isSample: true,
  },
  {
    id: 'opp-106',
    title: 'Quality Assurance & Testing Trainee',
    companyId: 'comp-tonle-commerce',
    companyName: 'Tonle Commerce',
    companyIndustry: 'Retail Technology',
    companyVerified: true,
    location: 'Battambang',
    workMode: 'Remote',
    type: 'Part-time',
    experienceLevel: 'Student / Intern',
    salaryRange: '$200 – $300 / mo',
    deadline: 'Sample · Cohort preview',
    postedLabel: 'Sample listing',
    summary:
      'Learn structured software testing by writing test cases, verifying mobile flows, and documenting reproducible bug reports.',
    responsibilities: [
      'Execute regression checklists before weekly releases',
      'Write clear bug reports with steps and screenshots',
      'Verify fixes across desktop and mobile browsers',
    ],
    requiredSkills: ['QA Testing', 'Bug Reporting', 'Web Browsers', 'Attention to Detail'],
    readinessChecklist: [
      'Ability to write clear step-by-step reproduction notes',
      'Reliable internet connection for remote standups',
      'Curiosity about how web applications behave',
    ],
    featured: false,
    isSample: true,
  },
]

export const CAREER_JOURNEY_STAGES: CareerJourneyStage[] = [
  {
    id: 'discover',
    step: '01',
    title: 'Discover',
    shortLabel: 'Discover',
    headline: 'Find opportunities with transparent expectations',
    description:
      'Filter verified internships, entry-level roles, and full-time openings across Cambodia by city, work mode, and actual skill criteria—not vague buzzwords.',
    highlights: [
      'Clear salary bands and work-mode labels',
      'Dedicated student and graduate filters',
      'Verified employer trust indicators',
    ],
    previewTitle: 'Opportunity matching criteria',
    previewMetricLabel: 'Search clarity',
    previewMetricValue: '100% structured',
    previewItems: [
      { label: 'Phnom Penh · Hybrid internships', status: 'Filtered', tone: 'indigo' },
      { label: 'Transparent skill checklist', status: 'Visible', tone: 'emerald' },
      { label: 'Employer verification badge', status: 'Checked', tone: 'emerald' },
    ],
  },
  {
    id: 'prepare',
    step: '02',
    title: 'Prepare',
    shortLabel: 'Prepare',
    headline: 'See what skills are needed before you apply',
    description:
      'Bridge the gap between university coursework and employer expectations using transparent readiness checklists and project-based evidence.',
    highlights: [
      'Role-by-role skill expectations without guesswork',
      'Showcase class or personal projects instead of empty resumes',
      'Actionable preparation items before submitting',
    ],
    previewTitle: 'Sample readiness checklist',
    previewMetricLabel: 'Criteria met',
    previewMetricValue: '3 of 4 ready',
    previewItems: [
      { label: 'Core technical fundamentals', status: 'Ready', tone: 'emerald' },
      { label: 'Portfolio project link attached', status: 'Ready', tone: 'emerald' },
      { label: 'Role-specific workflow practice', status: 'In progress', tone: 'amber' },
    ],
  },
  {
    id: 'apply',
    step: '03',
    title: 'Apply',
    shortLabel: 'Apply',
    headline: 'Submit focused applications with confidence',
    description:
      'Apply directly to verified employers with a structured candidate profile, private CV handling, and zero placement fees.',
    highlights: [
      'Private document storage for candidate CVs',
      'No hidden agency fees or third-party redirects',
      'Duplicate-application protection and clear deadlines',
    ],
    previewTitle: 'Application submission checklist',
    previewMetricLabel: 'Data privacy',
    previewMetricValue: 'Protected',
    previewItems: [
      { label: 'Structured profile & education summary', status: 'Included', tone: 'indigo' },
      { label: 'Private CV attachment (Phase 2)', status: 'Planned', tone: 'neutral' },
      { label: 'Direct employer submission', status: 'Verified', tone: 'emerald' },
    ],
  },
  {
    id: 'track',
    step: '04',
    title: 'Track',
    shortLabel: 'Track',
    headline: 'Follow every application stage in one timeline',
    description:
      'Replace silent email black holes with clear status milestones from submission to shortlist and interview scheduling.',
    highlights: [
      'Timestamped status history for every role',
      'Saved opportunities separated from active applications',
      'Clear employer feedback checkpoints',
    ],
    previewTitle: 'Sample application timeline',
    previewMetricLabel: 'Active status',
    previewMetricValue: 'Shortlisted',
    previewItems: [
      { label: 'Application submitted', status: 'Completed', tone: 'emerald' },
      { label: 'Employer profile review', status: 'Completed', tone: 'emerald' },
      { label: 'Technical / team interview', status: 'Scheduled', tone: 'indigo' },
    ],
  },
  {
    id: 'hired',
    step: '05',
    title: 'Get Hired',
    shortLabel: 'Get Hired',
    headline: 'Step into your first role or next career milestone',
    description:
      'Move from preparation to real employment with clear offer expectations, fair onboarding standards, and continued career growth.',
    highlights: [
      'Transparent role scope and compensation',
      'Designed for long-term career progression in Cambodia',
      'Built to connect universities, graduates, and employers',
    ],
    previewTitle: 'Career outcome readiness',
    previewMetricLabel: 'Journey goal',
    previewMetricValue: 'Hired & growing',
    previewItems: [
      { label: 'Verified offer & role scope', status: 'Aligned', tone: 'emerald' },
      { label: 'Onboarding expectations shared', status: 'Clear', tone: 'indigo' },
      { label: 'Next career milestone tracked', status: 'Active', tone: 'neutral' },
    ],
  },
]

export const STUDENT_PATHWAYS: StudentPathway[] = [
  {
    id: 'path-internships',
    audience: 'Year 2–4 University Students',
    title: 'Structured internships without connections',
    description:
      'Browse student-friendly internships that specify mentorship, weekly hours, and honest stipend ranges upfront.',
    checklist: [
      'Filter specifically for Student / Intern roles',
      'See required tools before applying',
      'Avoid unpaid or vague internship postings',
    ],
    filterType: 'Internship',
    filterLevel: 'Student / Intern',
  },
  {
    id: 'path-graduates',
    audience: 'Fresh Graduates',
    title: 'Prove capability with projects, not years served',
    description:
      'Entry-level listings focus on practical readiness checklists—such as capstone projects, Git repositories, or design case studies.',
    checklist: [
      'Role-specific readiness criteria on every card',
      'Clear distinction between Intern and Entry-level',
      'No "3–5 years experience" traps on junior listings',
    ],
    filterType: 'Full-time',
    filterLevel: 'Entry-level',
  },
  {
    id: 'path-career-offices',
    audience: 'Campus & Career Readiness',
    title: 'Built to partner with Cambodian universities',
    description:
      'Designed around how students transition from classrooms in Phnom Penh, Siem Reap, and Battambang into modern workplaces.',
    checklist: [
      'Aligned with Cambodia-first locations & hybrid work',
      'Transparent expectations for first-time applicants',
      'University portal integration planned on roadmap',
    ],
    filterType: 'All',
    filterLevel: 'All',
  },
]

export const TRUST_PILLARS: TrustPillar[] = [
  {
    id: 'trust-verification',
    title: 'Employer identity verification',
    description:
      'Every employer profile undergoes registration, official contact domain, and legitimacy checks before receiving a verified badge.',
    detail: 'FR-EMP-02 & FR-ADM-01 compliance baseline',
  },
  {
    id: 'trust-scam-protection',
    title: 'Zero-fee & anti-scam standards',
    description:
      'Job seekers never pay to apply. Suspicious listings can be flagged for moderation review, protecting students from predatory offers.',
    detail: 'FR-CAN-07 reporting & admin moderation workflow',
  },
  {
    id: 'trust-privacy',
    title: 'Private candidate data handling',
    description:
      'Resumes and personal details are never exposed via public links. Data access is scoped strictly to authorized hiring workflows.',
    detail: 'Private CV storage & role-based access design',
  },
]
