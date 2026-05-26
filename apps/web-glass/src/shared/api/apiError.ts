import axios from 'axios'

type ApiErrorPayload = {
  message?: string
}

export function getApiErrorMessage(error: unknown, fallbackMessage: string) {
  if (axios.isAxiosError(error)) {
    const apiError = error.response?.data as ApiErrorPayload | undefined
    const correlationId = error.response?.headers?.['x-correlation-id'] as string | undefined
    const message = apiError?.message ?? error.message ?? fallbackMessage

    if (correlationId) {
      return `${message} Reference: ${correlationId}`
    }

    return message
  }

  if (error instanceof Error) {
    return error.message
  }

  return fallbackMessage
}
