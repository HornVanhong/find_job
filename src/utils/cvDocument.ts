import type { ApplicationDocumentMeta, SavedCvDocument } from '../types/opportunity.ts'
import { isValidCvDocument } from './applicationValidation.ts'

export const MAX_PERSISTED_CV_DATA_URL_BYTES = 2_500_000

export function isPdfDocument(doc: Pick<ApplicationDocumentMeta, 'originalName' | 'mimeType'> | null | undefined): boolean {
  if (!doc) return false
  return (
    doc.mimeType === 'application/pdf' ||
    doc.originalName.trim().toLowerCase().endsWith('.pdf')
  )
}

export function buildSavedCvRecord(
  meta: ApplicationDocumentMeta,
  options: {
    dataUrl?: string
    isSample?: boolean
    nowIso?: string
  } = {},
): SavedCvDocument {
  if (!isValidCvDocument(meta)) {
    throw new Error('Please choose a valid PDF, DOC, or DOCX file (max 5 MB).')
  }

  const nowIso = options.nowIso ?? new Date().toISOString()
  const randomSuffix = Math.random().toString(36).slice(2, 6)

  return {
    id: `cv-${Date.now()}-${randomSuffix}`,
    originalName: meta.originalName.trim(),
    mimeType: meta.mimeType || 'application/octet-stream',
    sizeBytes: meta.sizeBytes,
    uploadedAt: nowIso,
    dataUrl: options.dataUrl,
    isSample: options.isSample,
  }
}

function escapePdfText(value: string): string {
  return value.replace(/\\/g, '\\\\').replace(/\(/g, '\\(').replace(/\)/g, '\\)')
}

/**
 * Generates a valid single-page client-side PDF template so guests can preview
 * the PDF viewer without uploading a personal file.
 */
export function buildSampleCvPdfBytes(): Uint8Array {
  const lines = [
    { text: 'NEXTSTEP CAMBODIA - SAMPLE CV PREVIEW TEMPLATE', size: 15, y: 745 },
    { text: 'Illustrative placeholder document (Phase 1 preview only)', size: 10, y: 724 },
    { text: '--------------------------------------------------------------------', size: 10, y: 706 },
    { text: 'Candidate Profile', size: 12, y: 682 },
    { text: 'Target Track: Early-Career Software / Product Internships', size: 10, y: 664 },
    { text: 'Location: Phnom Penh, Cambodia (On-site / Hybrid)', size: 10, y: 648 },
    { text: 'Education & Coursework', size: 12, y: 618 },
    { text: '- B.Sc. Computer Science / Software Engineering (Sample Student)', size: 10, y: 600 },
    { text: '- Core coursework: Web Engineering, Databases, UI/UX Prototyping', size: 10, y: 584 },
    { text: 'Readiness Evidence', size: 12, y: 554 },
    { text: '- Capstone REST API + PostgreSQL schema documentation', size: 10, y: 536 },
    { text: '- Accessible Vue 3 + TypeScript frontend portfolio repository', size: 10, y: 520 },
    { text: 'Core Skills', size: 12, y: 490 },
    { text: 'TypeScript, Vue 3, Tailwind CSS, Java / Spring Basics, SQL, Git', size: 10, y: 472 },
  ]

  const textOps = lines
    .map(
      (line) =>
        `BT /F1 ${line.size} Tf 54 ${line.y} Td (${escapePdfText(line.text)}) Tj ET`,
    )
    .join('\n')

  const streamContent = `${textOps}\n`
  const encoder = new TextEncoder()
  const streamLength = encoder.encode(streamContent).length

  const objects = [
    '1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n',
    '2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n',
    '3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n',
    `4 0 obj\n<< /Length ${streamLength} >>\nstream\n${streamContent}endstream\nendobj\n`,
    '5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n',
  ]

  let pdf = '%PDF-1.4\n'
  const offsets: number[] = [0]

  for (const obj of objects) {
    offsets.push(encoder.encode(pdf).length)
    pdf += obj
  }

  const xrefOffset = encoder.encode(pdf).length
  pdf += `xref\n0 ${objects.length + 1}\n`
  pdf += '0000000000 65535 f \n'
  for (let i = 1; i < offsets.length; i += 1) {
    pdf += `${String(offsets[i]).padStart(10, '0')} 00000 n \n`
  }
  pdf += `trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\nstartxref\n${xrefOffset}\n%%EOF`

  return encoder.encode(pdf)
}

export function createSamplePdfDataUrl(): string {
  const bytes = buildSampleCvPdfBytes()
  let binary = ''
  for (const byte of bytes) {
    binary += String.fromCharCode(byte)
  }
  return `data:application/pdf;base64,${btoa(binary)}`
}

export function dataUrlToBlobUrl(dataUrl: string): string | null {
  if (typeof window === 'undefined' || typeof URL === 'undefined') return null
  try {
    const commaIdx = dataUrl.indexOf(',')
    if (commaIdx === -1) return null
    const header = dataUrl.slice(0, commaIdx)
    const base64 = dataUrl.slice(commaIdx + 1)
    const mimeMatch = header.match(/data:([^;]+);base64/)
    const mimeType = mimeMatch?.[1] ?? 'application/pdf'
    const binary = atob(base64)
    const bytes = new Uint8Array(binary.length)
    for (let i = 0; i < binary.length; i += 1) {
      bytes[i] = binary.charCodeAt(i)
    }
    const blob = new Blob([bytes], { type: mimeType })
    return URL.createObjectURL(blob)
  } catch {
    return null
  }
}

export function readFileAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        resolve(reader.result)
        return
      }
      reject(new Error('Unable to read CV file preview.'))
    }
    reader.onerror = () => reject(new Error('Unable to read CV file preview.'))
    reader.readAsDataURL(file)
  })
}
