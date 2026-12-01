import axios from 'axios'
import type { AxiosError, InternalAxiosRequestConfig } from 'axios'
import type { AuthTokens } from '../types/auth'

interface ConfigComRetry extends InternalAxiosRequestConfig {
  _retry?: boolean
}

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? '/api',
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

// anexa o token em toda requisição, se existir
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  } else {
    config.headers.delete('Authorization')
  }
  return config
})

let renovacaoEmAndamento: Promise<AuthTokens> | null = null

function limparSessaoLocal() {
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
}

http.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (!axios.isAxiosError(error)) return Promise.reject(error)

    const config = error.config as ConfigComRetry | undefined
    const url = config?.url ?? ''
    const rotaAuth = /\/auth\/(login|refresh|logout)(?:$|\?)/.test(url)
    if (error.response?.status !== 401 || !config || rotaAuth) {
      return Promise.reject(error)
    }

    if (config._retry) {
      limparSessaoLocal()
      window.location.assign('/login')
      return Promise.reject(error)
    }

    const tokenAtual = localStorage.getItem('token')
    const autorizacaoUsada = config.headers.get('Authorization')
    if (tokenAtual && autorizacaoUsada && autorizacaoUsada !== `Bearer ${tokenAtual}`) {
      config._retry = true
      return http(config)
    }

    if (!tokenAtual || !autorizacaoUsada) {
      limparSessaoLocal()
      window.location.assign('/login')
      return Promise.reject(error)
    }

    const refreshToken = localStorage.getItem('refreshToken')
    if (!refreshToken) {
      limparSessaoLocal()
      window.location.assign('/login')
      return Promise.reject(error)
    }

    config._retry = true
    if (!renovacaoEmAndamento) {
      const tokenOriginal = tokenAtual
      renovacaoEmAndamento = http
        .post<AuthTokens>('/auth/refresh', { refreshToken })
        .then(({ data }) => {
          if (!data.token || !data.refreshToken) {
            throw new Error('Resposta inválida ao renovar a sessão.')
          }
          if (
            localStorage.getItem('token') === tokenOriginal &&
            localStorage.getItem('refreshToken') === refreshToken
          ) {
            localStorage.setItem('token', data.token)
            localStorage.setItem('refreshToken', data.refreshToken)
          }
          return data
        })
        .catch((erroRenovacao: AxiosError) => {
          if (erroRenovacao.response?.status === 401) {
            limparSessaoLocal()
            window.location.assign('/login')
          }
          throw erroRenovacao
        })
        .finally(() => {
          renovacaoEmAndamento = null
        })
    }

    try {
      const tokens = await renovacaoEmAndamento
      if (
        localStorage.getItem('token') !== tokens.token ||
        localStorage.getItem('refreshToken') !== tokens.refreshToken
      ) {
        return Promise.reject(error)
      }
      return http(config)
    } catch (erroRenovacao) {
      return Promise.reject(erroRenovacao)
    }
  },
)
