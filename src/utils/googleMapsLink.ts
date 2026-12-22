/**
 * Validates and normalizes an optional Google Maps link for interview/office location.
 * Only allows Google Maps URLs (maps.app.goo.gl, goo.gl/maps, maps.google.com, google.com/maps)
 * upgraded to https://.
 */
export function normalizeGoogleMapsLink(raw: string | null | undefined): string | null {
  if (!raw) return null
  const trimmed = raw.trim()
  if (!trimmed) return null

  if (/\s/.test(trimmed)) {
    throw new Error(
      'Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...).',
    )
  }

  const withScheme =
    trimmed.toLowerCase().startsWith('http://') || trimmed.toLowerCase().startsWith('https://')
      ? trimmed
      : `https://${trimmed}`

  let parsed: URL
  try {
    parsed = new URL(withScheme)
  } catch {
    throw new Error(
      'Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...).',
    )
  }

  const host = parsed.hostname.toLowerCase()
  const path = parsed.pathname || ''

  const isShortMapHost = host === 'maps.app.goo.gl' && path.length > 1
  const isLegacyGooGl = host === 'goo.gl' && path.startsWith('/maps/')
  const isMapsSubdomain = host === 'maps.google.com' || host.startsWith('maps.google.com.')
  const isGoogleMapsPath =
    (host === 'google.com' ||
      host === 'www.google.com' ||
      host.startsWith('google.com.') ||
      host.startsWith('www.google.com.')) &&
    path.startsWith('/maps')

  if (!isShortMapHost && !isLegacyGooGl && !isMapsSubdomain && !isGoogleMapsPath) {
    throw new Error(
      'Enter a valid Google Maps link (e.g., https://maps.app.goo.gl/... or https://www.google.com/maps/...).',
    )
  }

  parsed.protocol = 'https:'
  return parsed.toString()
}
