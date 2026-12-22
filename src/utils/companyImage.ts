export const MAX_COMPANY_LOGO_BYTES = 2 * 1024 * 1024

const ALLOWED_IMAGE_MIME_TYPES = new Set(['image/png', 'image/jpeg', 'image/webp'])
const ALLOWED_IMAGE_EXTENSIONS = ['.png', '.jpg', '.jpeg', '.webp']

export interface CompanyLogoMeta {
  name: string
  type: string
  size: number
}

export function getCompanyMonogram(companyName: string): string {
  const letters = companyName
    .split(/\s+/)
    .filter(Boolean)
    .map((word) => word[0])
    .slice(0, 2)
    .join('')
    .toUpperCase()
  return letters || 'CO'
}

export function validateCompanyLogoFile(file: CompanyLogoMeta | null | undefined): string | null {
  if (!file) {
    return 'Please choose an image file (PNG, JPG, or WebP).'
  }
  if (file.size <= 0) {
    return 'Selected image file is empty.'
  }
  if (file.size > MAX_COMPANY_LOGO_BYTES) {
    return 'Company image must be 2 MB or smaller.'
  }

  const lowerName = file.name.trim().toLowerCase()
  const hasValidExt = ALLOWED_IMAGE_EXTENSIONS.some((ext) => lowerName.endsWith(ext))
  const normalizedMime = file.type.trim().toLowerCase()
  const hasValidMime = normalizedMime === '' || ALLOWED_IMAGE_MIME_TYPES.has(normalizedMime)

  if (!hasValidExt || !hasValidMime) {
    return 'Only PNG, JPG, and WebP images are supported for company logos.'
  }
  return null
}
