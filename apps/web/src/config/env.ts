export type AppEnv = 'dev' | 'test' | 'pre'

const defaultEnv: AppEnv = 'dev'
const fallbackApiBaseUrl = 'http://127.0.0.1:8080'
const fallbackFileBaseUrl = `${fallbackApiBaseUrl}/files`

function readAppEnv(value: string | undefined): AppEnv {
  if (value === 'dev' || value === 'test' || value === 'pre') {
    return value
  }

  return defaultEnv
}

function readBoolean(value: string | undefined): boolean {
  return value === 'true' || value === '1'
}

function readPositiveNumber(value: string | undefined, fallback: number): number {
  const parsed = Number(value)

  if (Number.isFinite(parsed) && parsed > 0) {
    return parsed
  }

  return fallback
}

export const appRuntimeEnv = Object.freeze({
  appEnv: readAppEnv(import.meta.env.VITE_APP_ENV),
  appTitle: import.meta.env.VITE_APP_TITLE?.trim() || 'Ader Next',
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL?.trim() || fallbackApiBaseUrl,
  apiTimeout: readPositiveNumber(import.meta.env.VITE_API_TIMEOUT, 10_000),
  enableTelemetry: readBoolean(import.meta.env.VITE_ENABLE_TELEMETRY),
  fileBaseUrl: import.meta.env.VITE_FILE_BASE_URL?.trim() || fallbackFileBaseUrl,
})
