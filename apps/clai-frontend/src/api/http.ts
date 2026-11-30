import axios, { type InternalAxiosRequestConfig } from 'axios'

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
}

const baseURL = import.meta.env.VITE_API_URL ?? '/api'

export const http = axios.create({
  baseURL,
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

// anexa o Access Token em toda requisição, se existir
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let promessaRefreshEmAndamento: Promise<string | null> | null = null

async function tentarRenovarTokenRtr(): Promise<string | null> {
  const refreshTokenAtual = localStorage.getItem('refreshToken')
  if (!refreshTokenAtual) {
    return null
  }
  try {
    const response = await axios.post<{ token: string; refreshToken?: string }>(
      `${baseURL}/auth/refresh`,
      { refreshToken: refreshTokenAtual },
      { headers: { 'X-API-Version': '1' } },
    )
    const novoToken = response.data.token
    const novoRefresh = response.data.refreshToken
    if (novoToken) {
      localStorage.setItem('token', novoToken)
    }
    if (novoRefresh) {
      localStorage.setItem('refreshToken', novoRefresh)
    }
    return novoToken ?? null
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

    const configOriginal = error.config as
      | (InternalAxiosRequestConfig & { _retryRtr?: boolean })
      | undefined
    const url = configOriginal?.url ?? ''
    const rotaDeAuth =
      url.includes('/auth/login') ||
      url.includes('/auth/refresh') ||
      url.includes('/auth/logout')

    if (rotaDeAuth) {
      return Promise.reject(error)
    }

    // Tenta renovar uma única vez via Refresh Token Rotation (RTR)
    if (configOriginal && !configOriginal._retryRtr && localStorage.getItem('refreshToken')) {
      configOriginal._retryRtr = true
      if (!promessaRefreshEmAndamento) {
        promessaRefreshEmAndamento = tentarRenovarTokenRtr().finally(() => {
          promessaRefreshEmAndamento = null
        })
      }
      const novoAccessToken = await promessaRefreshEmAndamento
      if (novoAccessToken) {
        configOriginal.headers.Authorization = `Bearer ${novoAccessToken}`
        return http(configOriginal)
      }
    }

    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    window.location.assign('/login')
    return Promise.reject(error)
  },
)
