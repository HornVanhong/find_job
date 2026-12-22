import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import {
  MAX_CV_SIZE_BYTES,
  createJobApplicationRecord,
  formatFileSize,
  hasActiveApplication,
  isValidCvDocument,
  transitionApplicationStatus,
  validateApplicationForm,
} from '../src/utils/applicationValidation.ts'
import {
  buildSampleCvPdfBytes,
  buildSavedCvRecord,
  createSamplePdfDataUrl,
  isPdfDocument,
} from '../src/utils/cvDocument.ts'

const validInput = {
  opportunityId: 'opp-backend-java',
  fullName: 'Sokha Dara',
  email: 'sokha.dara@example.com',
  phone: '+855 12 345 678',
  location: 'Phnom Penh',
  portfolioUrl: 'https://github.com/sokhadara',
  coverLetter: 'Excited to contribute Java and Spring Boot capstone experience.',
  cvDocument: {
    originalName: 'sokha-cv.pdf',
    mimeType: 'application/pdf',
    sizeBytes: 245_000,
  },
  confirmedChecklistItems: ['1 REST API project with PostgreSQL or MySQL'],
}

describe('applicationValidation helpers', () => {
  it('validates allowed CV metadata and rejects oversized or unsupported files', () => {
    assert.equal(isValidCvDocument(validInput.cvDocument), true)
    assert.equal(
      isValidCvDocument({
        originalName: 'resume.docx',
        mimeType: '',
        sizeBytes: 120_000,
      }),
      true,
    )
    assert.equal(
      isValidCvDocument({
        originalName: 'script.exe',
        mimeType: 'application/octet-stream',
        sizeBytes: 1024,
      }),
      false,
    )
    assert.equal(
      isValidCvDocument({
        originalName: 'huge.pdf',
        mimeType: 'application/pdf',
        sizeBytes: MAX_CV_SIZE_BYTES + 1,
      }),
      false,
    )
  })

  it('returns clear field validation errors for invalid form data', () => {
    const errors = validateApplicationForm({
      fullName: 'A',
      email: 'not-an-email',
      phone: '123',
      location: '',
      portfolioUrl: 'ftp://invalid.example.com',
      cvDocument: undefined,
    })

    assert.ok(errors.fullName)
    assert.ok(errors.email)
    assert.ok(errors.phone)
    assert.ok(errors.location)
    assert.ok(errors.portfolioUrl)
    assert.ok(errors.cvDocument)
  })

  it('creates an application record and blocks duplicate active submissions for the same role', () => {
    const record = createJobApplicationRecord(validInput, [], '2026-12-22T08:00:00.000Z')
    assert.equal(record.status, 'submitted')
    assert.equal(record.events.length, 1)
    assert.equal(hasActiveApplication([record], validInput.opportunityId), true)

    assert.throws(
      () => createJobApplicationRecord(validInput, [record]),
      /already submitted/i,
    )
  })

  it('allows re-applying once an existing application is withdrawn and logs status events', () => {
    const initial = createJobApplicationRecord(validInput, [], '2026-12-22T08:00:00.000Z')
    const inReview = transitionApplicationStatus(
      initial,
      'in_review',
      'Employer review started in preview mode.',
      '2026-12-22T08:05:00.000Z',
    )
    assert.equal(inReview.status, 'in_review')
    assert.equal(inReview.events.length, 2)

    const withdrawn = transitionApplicationStatus(
      inReview,
      'withdrawn',
      'Withdrawn by candidate in Phase 1 preview.',
      '2026-12-22T08:10:00.000Z',
    )
    assert.equal(withdrawn.status, 'withdrawn')
    assert.equal(withdrawn.events.length, 3)
    assert.equal(hasActiveApplication([withdrawn], validInput.opportunityId), false)

    const reapplied = createJobApplicationRecord(validInput, [withdrawn], '2026-12-22T08:15:00.000Z')
    assert.equal(reapplied.status, 'submitted')
  })

  it('formats file sizes cleanly', () => {
    assert.equal(formatFileSize(0), '0 KB')
    assert.equal(formatFileSize(15_360), '15 KB')
    assert.equal(formatFileSize(2 * 1024 * 1024), '2.0 MB')
  })
})

describe('cvDocument helpers', () => {
  it('identifies PDF documents and rejects invalid CV uploads when building records', () => {
    assert.equal(isPdfDocument({ originalName: 'Resume.PDF', mimeType: '' }), true)
    assert.equal(isPdfDocument({ originalName: 'Resume.docx', mimeType: '' }), false)

    const saved = buildSavedCvRecord(
      {
        originalName: 'candidate-cv.pdf',
        mimeType: 'application/pdf',
        sizeBytes: 120_000,
      },
      { isSample: true, nowIso: '2026-12-22T08:00:00.000Z' },
    )
    assert.equal(saved.originalName, 'candidate-cv.pdf')
    assert.equal(saved.isSample, true)

    assert.throws(() =>
      buildSavedCvRecord({
        originalName: 'malware.exe',
        mimeType: 'application/octet-stream',
        sizeBytes: 500,
      }),
    )
  })

  it('builds valid PDF header bytes and data URL for sample CV preview', () => {
    const bytes = buildSampleCvPdfBytes()
    const header = new TextDecoder().decode(bytes.slice(0, 8))
    assert.equal(header, '%PDF-1.4')

    const dataUrl = createSamplePdfDataUrl()
    assert.equal(dataUrl.startsWith('data:application/pdf;base64,'), true)
  })
})
