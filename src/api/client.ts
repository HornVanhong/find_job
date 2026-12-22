export interface ApiErrorPayload {
  code?: string
  message?: string
  details?: Record<string, unknown>
  traceId?: string
}

export class ApiClientError extends Error {
  readonly status: number
  readonly code: string
  readonly details: Record<string, unknown>

  constructor(status: number, code: string, message: string, details: Record<string, unknown> = {}) {
    super(message)
    this.status = status
    this.code = code
    this.details = details
  }
}

export async function apiRequest<T>(path: string, init: RequestInit = {}): Promise<T> {
  const isFormData = typeof FormData !== 'undefined' && init.body instanceof FormData
  const headers = new Headers(init.headers)
  if (!isFormData && init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  const response = await fetch(path, {
    ...init,
    headers,
    credentials: 'include',
  })

  if (response.status === 204) {
    return undefined as T
  }

  const contentType = response.headers.get('Content-Type') ?? ''
  const isJson = contentType.includes('application/json')

  if (!response.ok) {
    if (isJson) {
      const payload = (await response.json().catch(() => ({}))) as ApiErrorPayload
      const detailText =
        payload.details && Object.keys(payload.details).length > 0
          ? Object.entries(payload.details)
              .map(([k, v]) => `${k}: ${String(v)}`)
              .join(', ')
          : ''
      const baseMsg = payload.message ?? `Request failed (${response.status})`
      throw new ApiClientError(
        response.status,
        payload.code ?? 'API_ERROR',
        detailText ? `${baseMsg} (${detailText})` : baseMsg,
        payload.details ?? {},
      )
    }
    throw new ApiClientError(response.status, 'HTTP_ERROR', `Request failed (${response.status})`)
  }

  if (isJson) {
    return (await response.json()) as T
  }
  return undefined as T
}
