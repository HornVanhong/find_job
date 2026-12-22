const TELEGRAM_HANDLE_REGEX = /^[A-Za-z0-9_+/]{3,64}(\?[A-Za-z0-9_=&+-]+)?$/
const TELEGRAM_HOSTS = new Set(['t.me', 'www.t.me', 'telegram.me', 'www.telegram.me'])

/**
 * Normalizes a Telegram link or @username into a safe https://t.me/... URL.
 * Returns null if empty, or throws an Error with a clear validation message if invalid.
 */
export function normalizeTelegramLink(raw: string | null | undefined): string | null {
  if (!raw) return null
  const trimmed = raw.trim()
  if (!trimmed) return null

  if (trimmed.startsWith('@')) {
    const handle = trimmed.slice(1)
    if (!/^[A-Za-z0-9_]{3,64}$/.test(handle)) {
      throw new Error('Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr).')
    }
    return `https://t.me/${handle}`
  }

  const withScheme =
    trimmed.toLowerCase().startsWith('http://') || trimmed.toLowerCase().startsWith('https://')
      ? trimmed
      : `https://${trimmed}`

  let parsed: URL
  try {
    parsed = new URL(withScheme)
  } catch {
    throw new Error('Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr).')
  }

  const host = parsed.hostname.toLowerCase()
  const rawPath = parsed.pathname.replace(/^\/+/, '')
  const pathWithQuery = `${rawPath}${parsed.search}`

  if (!TELEGRAM_HOSTS.has(host) || !TELEGRAM_HANDLE_REGEX.test(pathWithQuery)) {
    throw new Error('Enter a valid Telegram link or username (e.g., https://t.me/your_hr or @your_hr).')
  }

  return `https://t.me/${pathWithQuery}`
}

export function formatTelegramHandleLabel(url: string | null | undefined): string {
  if (!url) return ''
  try {
    const parsed = new URL(url)
    const slug = parsed.pathname.replace(/^\/+/, '')
    return slug && !slug.startsWith('+') ? `@${slug}` : parsed.hostname + parsed.pathname
  } catch {
    return url
  }
}
