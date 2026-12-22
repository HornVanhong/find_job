import assert from 'node:assert/strict'
import test from 'node:test'
import {
  MAX_COMPANY_LOGO_BYTES,
  getCompanyMonogram,
  validateCompanyLogoFile,
} from '../src/utils/companyImage.ts'

test('getCompanyMonogram returns two initials or fallback', () => {
  assert.equal(getCompanyMonogram('Mekong Digital Labs'), 'MD')
  assert.equal(getCompanyMonogram('Angkor'), 'A')
  assert.equal(getCompanyMonogram('   '), 'CO')
})

test('validateCompanyLogoFile accepts PNG, JPG, and WebP within 2 MB', () => {
  assert.equal(
    validateCompanyLogoFile({ name: 'logo.png', type: 'image/png', size: 24_000 }),
    null,
  )
  assert.equal(
    validateCompanyLogoFile({ name: 'brand.jpeg', type: 'image/jpeg', size: 512_000 }),
    null,
  )
  assert.equal(
    validateCompanyLogoFile({ name: 'avatar.webp', type: 'image/webp', size: MAX_COMPANY_LOGO_BYTES }),
    null,
  )
})

test('validateCompanyLogoFile rejects SVG, empty, and oversized files', () => {
  assert.match(
    validateCompanyLogoFile({ name: 'logo.svg', type: 'image/svg+xml', size: 1024 }) ?? '',
    /PNG, JPG, and WebP/,
  )
  assert.match(
    validateCompanyLogoFile({ name: 'empty.png', type: 'image/png', size: 0 }) ?? '',
    /empty/,
  )
  assert.match(
    validateCompanyLogoFile({ name: 'huge.png', type: 'image/png', size: MAX_COMPANY_LOGO_BYTES + 1 }) ?? '',
    /2 MB/,
  )
})
