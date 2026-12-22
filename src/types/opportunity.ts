export type OpportunityType = 'Full-time' | 'Internship' | 'Part-time' | 'Contract'

export type ExperienceLevel = 'Student / Intern' | 'Entry-level' | 'Mid-level'

export type WorkMode = 'On-site' | 'Hybrid' | 'Remote'

export type VerificationStatus = 'verified' | 'pending'

export type BadgeTone = 'neutral' | 'indigo' | 'emerald' | 'amber'

export interface CompanySummary {
  id: string
  name: string
  slug: string
  industry: string
  location: string
  size: string
  verificationStatus: VerificationStatus
  verificationChecks: string[]
  description: string
  openRolesCount: number
  isSample: true
}

export interface Opportunity {
  id: string
  title: string
  companyId: string
  companyName: string
  companyIndustry: string
  companyVerified: boolean
  location: string
  workMode: WorkMode
  type: OpportunityType
  experienceLevel: ExperienceLevel
  salaryRange: string
  deadline: string
  postedLabel: string
  summary: string
  responsibilities: string[]
  requiredSkills: string[]
  readinessChecklist: string[]
  featured?: boolean
  isSample: true
}

export interface CareerJourneyStage {
  id: 'discover' | 'prepare' | 'apply' | 'track' | 'hired'
  step: string
  title: string
  shortLabel: string
  headline: string
  description: string
  highlights: string[]
  previewTitle: string
  previewMetricLabel: string
  previewMetricValue: string
  previewItems: {
    label: string
    status: string
    tone: BadgeTone
  }[]
}

export interface StudentPathway {
  id: string
  audience: string
  title: string
  description: string
  checklist: string[]
  filterType: 'All' | OpportunityType
  filterLevel: 'All' | ExperienceLevel
}

export interface TrustPillar {
  id: string
  title: string
  description: string
  detail: string
}

export type OpportunitySort = 'featured' | 'salary-desc' | 'company-asc'

export interface OpportunityFilterState {
  query: string
  location: string
  type: 'All' | OpportunityType
  level: 'All' | ExperienceLevel
  onlySaved: boolean
  onlyFeatured: boolean
  sortBy: OpportunitySort
}

export type ApplicationStatus = 'submitted' | 'in_review' | 'interview' | 'withdrawn'

export interface ApplicationDocumentMeta {
  originalName: string
  mimeType: string
  sizeBytes: number
}

export interface SavedCvDocument extends ApplicationDocumentMeta {
  id: string
  uploadedAt: string
  dataUrl?: string
  isSample?: boolean
}

export interface JobApplicationEvent {
  id: string
  oldStatus: ApplicationStatus | null
  newStatus: ApplicationStatus
  note: string
  createdAt: string
}

export interface JobApplication {
  id: string
  opportunityId: string
  fullName: string
  email: string
  phone: string
  location: string
  portfolioUrl?: string
  coverLetter?: string
  cvDocument: ApplicationDocumentMeta
  confirmedChecklistItems: string[]
  status: ApplicationStatus
  appliedAt: string
  events: JobApplicationEvent[]
  isSample: true
}

export interface ApplicationSubmissionInput {
  opportunityId: string
  fullName: string
  email: string
  phone: string
  location: string
  portfolioUrl?: string
  coverLetter?: string
  cvDocument: ApplicationDocumentMeta
  confirmedChecklistItems: string[]
}
