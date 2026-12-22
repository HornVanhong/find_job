import assert from 'node:assert/strict'
import test from 'node:test'
import { normalizeGoogleMapsLink } from '../src/utils/googleMapsLink.ts'

test('normalizeGoogleMapsLink normalizes valid Google Maps URLs', () => {
  assert.equal(normalizeGoogleMapsLink(''), null)
  assert.equal(
    normalizeGoogleMapsLink('maps.app.goo.gl/AbCdEf123'),
    'https://maps.app.goo.gl/AbCdEf123',
  )
  assert.equal(
    normalizeGoogleMapsLink('http://www.google.com/maps/place/Phnom+Penh'),
    'https://www.google.com/maps/place/Phnom+Penh',
  )
  assert.equal(
    normalizeGoogleMapsLink('https://goo.gl/maps/xyz789'),
    'https://goo.gl/maps/xyz789',
  )
})

test('normalizeGoogleMapsLink rejects non-Maps or unsafe URLs', () => {
  assert.throws(() => normalizeGoogleMapsLink('https://evil.example/maps'), /Google Maps/)
  assert.throws(() => normalizeGoogleMapsLink('https://www.google.com/search?q=phnom+penh'), /Google Maps/)
  assert.throws(() => normalizeGoogleMapsLink('javascript:alert(1)'), /Google Maps/)
})
