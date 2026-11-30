import axios from 'axios'
import type { InternalAxiosRequestConfig } from 'axios'

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
}

const API_BASE_URL = import.meta.env.VITE_API_URL ?? '/api'

export const http = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'X-API-Version': '1',
  },
})

export function extrairMensagemErro(error: unknown, fallback: string): string {
  if (axios.isAxiosError<ProblemDetail & { erro?: string; message?: string }>(error)) {
    const dados = error.response?.data
    if (dados?.detail) return dados.detail
    if (dados?.erro) return dados.erro
    if (dados?.message) return dados.message
    if (dados?.title) return dados.title
  }
  return fallback
}

// anexa o Access Token em toda requisição autenticada
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

interface RetryableRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean
}

let refreshPromise: Promise<string | null> | null = null

async function tentarRenovarTokenRtr(): Promise<string | null> {
  const refreshTokenAtual = localStorage.getItem('refreshToken')
  if (!refreshTokenAtual) {
    return null
  }

  try {
    const response = await axios.post<{ token: string; refreshToken?: string | null }>(
      `${API_BASE_URL}/auth/refresh`,
      { refreshToken: refreshTokenAtual },
      {
        headers: {
          'Content-Type': 'application/json',
          'X-API-Version': '1',
        },
      },
    )

    const novoToken = response.data?.token
    const novoRefreshToken = response.data?.refreshToken

    if (!novoToken) {
      return null
    }

    localStorage.setItem('token', novoToken)
    if (novoRefreshToken) {
      localStorage.setItem('refreshToken', novoRefreshToken)
    }
    return novoToken
  } catch {
    return null
  }
}

http.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (!axios.isAxiosError(error) || error.response?.status !== 401) {
      return Promise.reject(error)
    }

    const originalConfig = error.config as RetryableRequestConfig | undefined
    const url = originalConfig?.url ?? ''
    const rotaDeAuth =
      url.includes('/auth/login') ||
      url.includes('/auth/refresh') ||
      url.includes('/auth/logout')

    if (rotaDeAuth) {
      return Promise.reject(error)
    }

    // Tenta renovar automaticamente via Refresh Token Rotation (RTR) uma única vez
    if (originalConfig && !originalConfig._retry && localStorage.getItem('refreshToken')) {
      originalConfig._retry = true

      if (!refreshPromise) {
        refreshPromise = tentarRenovarTokenRtr().finally(() => {
          refreshPromise = null
        })
      }

      const novoAccessToken = await refreshPromise
      if (novoAccessToken) {
        originalConfig.headers.Authorization = `Bearer ${novoAccessToken}`
        return http(originalConfig)
      }
    }

    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    window.location.assign('/login')
    return Promise.reject(error)
  },
)
