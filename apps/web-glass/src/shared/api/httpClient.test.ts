import { describe, expect, it } from 'vitest'

import { resolveApiBaseUrl } from './httpClient'

describe('resolveApiBaseUrl', () => {
  it('uses the local default when no base URL is configured', () => {
    expect(resolveApiBaseUrl()).toBe('http://localhost:38080/api/v1')
  })

  it('appends the API base path when the configured URL points only to the backend host', () => {
    expect(resolveApiBaseUrl('https://dataflare-backend.onrender.com')).toBe('https://dataflare-backend.onrender.com/api/v1')
  })

  it('keeps the configured API base path and removes a trailing slash', () => {
    expect(resolveApiBaseUrl('https://dataflare-backend.onrender.com/api/v1/')).toBe('https://dataflare-backend.onrender.com/api/v1')
  })
})