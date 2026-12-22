import type {
  ApplicationDocumentMeta,
  ApplicationStatus,
  ApplicationSubmissionInput,
  JobApplication,
} from '../types/opportunity.ts'

export const MAX_CV_SIZE_BYTES = 5 * 1024 * 1024
export const MAX_COVER_LETTER_LENGTH = 800

const ALLOWED_CV_EXTENSIONS = ['.pdf', '.doc', '.docx'] as const
const ALLOWED_CV_MIME_TYPES = new Set([
  'application/pdf',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
])

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_PATTERN = /^[+\d\s()-]{7,24}$/

export function formatFileSize(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes <= 0) return '0 KB'
  if (bytes < 1024 * 1024) {
    return `${Math.max(1, Math.round(bytes / 1024))} KB`
  }
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

export function isValidCvDocument(doc: ApplicationDocumentMeta | null | undefined): boolean {
  if (!doc) return false
  const name = doc.originalName.trim().toLowerCase()
  if (!name) return false
  if (!Number.isFinite(doc.sizeBytes) || doc.sizeBytes <= 0 || doc.sizeBytes > MAX_CV_SIZE_BYTES) {
    return false
  }
  const hasAllowedExtension = ALLOWED_CV_EXTENSIONS.some((ext) => name.endsWith(ext))
  const hasAllowedMime = doc.mimeType ? ALLOWED_CV_MIME_TYPES.has(doc.mimeType) : false
  return hasAllowedExtension || hasAllowedMime
}

export function validateApplicationForm(
  input: Partial<Omit<ApplicationSubmissionInput, 'opportunityId' | 'confirmedChecklistItems'>>,
): Record<string, string> {
  const errors: Record<string, string> = {}
  const fullName = input.fullName?.trim() ?? ''
  const email = input.email?.trim() ?? ''
  const phone = input.phone?.trim() ?? ''
  const location = input.location?.trim() ?? ''
  const portfolioUrl = input.portfolioUrl?.trim() ?? ''
  const coverLetter = input.coverLetter?.trim() ?? ''

  if (fullName.length < 2) {
    errors.fullName = 'Please enter your full name (at least 2 characters).'
  }

  if (!EMAIL_PATTERN.test(email)) {
    errors.email = 'Please enter a valid email address.'
  }

  if (!PHONE_PATTERN.test(phone)) {
    errors.phone = 'Please enter a valid phone number (e.g., +855 12 345 678).'
  }

  if (!location) {
    errors.location = 'Please select your current location.'
  }

  if (!isValidCvDocument(input.cvDocument)) {
    errors.cvDocument = 'Please attach a PDF, DOC, or DOCX CV file (max 5 MB).'
  }

  if (portfolioUrl.length > 0) {
    try {
      const parsed = new URL(portfolioUrl)
      if (parsed.protocol !== 'https:' && parsed.protocol !== 'http:') {
        errors.portfolioUrl = 'Portfolio URL must start with https:// or http://.'
      }
    } catch {
      errors.portfolioUrl = 'Please enter a valid URL starting with https:// or http://.'
    }
  }

  if (coverLetter.length > MAX_COVER_LETTER_LENGTH) {
    errors.coverLetter = `Cover note must be ${MAX_COVER_LETTER_LENGTH} characters or fewer.`
  }

  return errors
}

export function hasActiveApplication(
  applications: readonly JobApplication[],
  opportunityId: string,
): boolean {
  return applications.some(
    (app) => app.opportunityId === opportunityId && app.status !== 'withdrawn',
  )
}

export function createJobApplicationRecord(
  input: ApplicationSubmissionInput,
  existing: readonly JobApplication[],
  nowIso = new Date().toISOString(),
): JobApplication {
  const errors = validateApplicationForm(input)
  const firstError = Object.values(errors)[0]
  if (firstError) {
    throw new Error(firstError)
  }

  if (hasActiveApplication(existing, input.opportunityId)) {
    throw new Error('You have already submitted an active preview application for this role.')
  }

  const randomSuffix = Math.random().toString(36).slice(2, 7)
  const appId = `app-${Date.now()}-${randomSuffix}`

  return {
    id: appId,
    opportunityId: input.opportunityId,
    fullName: input.fullName.trim(),
    email: input.email.trim(),
    phone: input.phone.trim(),
    location: input.location.trim(),
    portfolioUrl: input.portfolioUrl?.trim() || undefined,
    coverLetter: input.coverLetter?.trim() || undefined,
    cvDocument: {
      originalName: input.cvDocument.originalName.trim(),
      mimeType: input.cvDocument.mimeType || 'application/pdf',
      sizeBytes: input.cvDocument.sizeBytes,
    },
    confirmedChecklistItems: [...input.confirmedChecklistItems],
    status: 'submitted',
    appliedAt: nowIso,
    events: [
      {
        id: `evt-${Date.now()}-${randomSuffix}`,
        oldStatus: null,
        newStatus: 'submitted',
        note: 'Application submitted in Phase 1 preview workspace.',
        createdAt: nowIso,
      },
    ],
    isSample: true,
  }
}

export function transitionApplicationStatus(
  application: JobApplication,
  nextStatus: ApplicationStatus,
  note: string,
  nowIso = new Date().toISOString(),
): JobApplication {
  if (application.status === nextStatus) {
    return application
  }

  const randomSuffix = Math.random().toString(36).slice(2, 6)
  return {
    ...application,
    status: nextStatus,
    events: [
      ...application.events,
      {
        id: `evt-${Date.now()}-${randomSuffix}`,
        oldStatus: application.status,
        newStatus: nextStatus,
        note,
        createdAt: nowIso,
      },
    ],
  }
}
