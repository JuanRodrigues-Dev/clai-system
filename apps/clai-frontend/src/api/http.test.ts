import axios from 'axios'
import type { AxiosAdapter, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { http } from './http'
import { finalizarSessao, login, renovarSessao, salvarTokens } from '../features/auth/authService'

const adapterOriginal = http.defaults.adapter
const localStorageMock = new Map<string, string>()
const navegarParaLogin = vi.fn()

let chamadasRefresh = 0
let chamadasPrivadas = 0
let chamadasLogout = 0
let sempreUnauthorized = false
let aoRenovar: (config: InternalAxiosRequestConfig) => Promise<AxiosResponse>
let statusLogout = 204
let liberarRespostaAtrasada: (() => void) | undefined

function resposta(
  config: InternalAxiosRequestConfig,
  data: unknown = {},
  status = 200,
): AxiosResponse {
  return { config, data, status, statusText: status === 204 ? 'No Content' : 'OK', headers: {} }
}

function erroHttp(config: InternalAxiosRequestConfig, status: number): never {
  const response = resposta(config, { status, detail: 'Credenciais inválidas.' }, status)
  throw new axios.AxiosError('Request failed', 'ERR_BAD_REQUEST', config, undefined, response)
}

const adapter: AxiosAdapter = async (config) => {
  switch (config.url) {
    case '/auth/login':
      return resposta(config, { token: 'access-login', refreshToken: 'refresh-login' })
    case '/auth/refresh':
      chamadasRefresh += 1
      return aoRenovar(config)
    case '/auth/logout':
      chamadasLogout += 1
      expect(config.headers.get('X-API-Version')).toBe('1')
      expect(JSON.parse(String(config.data))).toEqual({ refreshToken: 'refresh-antigo' })
      if (statusLogout !== 204) erroHttp(config, statusLogout)
      return resposta(config, undefined, 204)
    case '/recurso-atrasado':
      if ((config as InternalAxiosRequestConfig & { _retry?: boolean })._retry) {
        chamadasPrivadas += 1
        if (!sempreUnauthorized && config.headers.get('Authorization') === 'Bearer access-rotacionado') {
          return resposta(config, { ok: true })
        }
        erroHttp(config, 401)
      }

      chamadasPrivadas += 1
      return new Promise<AxiosResponse>((_resolve, reject) => {
        liberarRespostaAtrasada = () => {
          try {
            erroHttp(config, 401)
          } catch (error) {
            reject(error)
          }
        }
      })
    default:
      chamadasPrivadas += 1
      if (!sempreUnauthorized && config.headers.get('Authorization') === 'Bearer access-rotacionado') {
        return resposta(config, { ok: true })
      }
      erroHttp(config, 401)
  }
}

function tokensAtuais() {
  return {
    token: localStorageMock.get('token') ?? null,
    refreshToken: localStorageMock.get('refreshToken') ?? null,
  }
}

describe('sessão HTTP com Refresh Token Rotation', () => {
  beforeEach(() => {
    localStorageMock.clear()
    localStorageMock.set('token', 'access-antigo')
    localStorageMock.set('refreshToken', 'refresh-antigo')
    chamadasRefresh = 0
    chamadasPrivadas = 0
    chamadasLogout = 0
    sempreUnauthorized = false
    statusLogout = 204
    liberarRespostaAtrasada = undefined
    navegarParaLogin.mockReset()
    aoRenovar = async (config) => {
      expect(config.headers.get('X-API-Version')).toBe('1')
      expect(JSON.parse(String(config.data))).toEqual({ refreshToken: 'refresh-antigo' })
      return resposta(config, { token: 'access-rotacionado', refreshToken: 'refresh-rotacionado' })
    }
    vi.stubGlobal('localStorage', {
      getItem: (key: string) => localStorageMock.get(key) ?? null,
      setItem: (key: string, value: string) => localStorageMock.set(key, value),
      removeItem: (key: string) => localStorageMock.delete(key),
    })
    vi.stubGlobal('window', { location: { assign: navegarParaLogin } })
    http.defaults.adapter = adapter
  })

  afterEach(() => {
    http.defaults.adapter = adapterOriginal
    vi.unstubAllGlobals()
  })

  it('persiste os dois tokens recebidos no login', async () => {
    localStorageMock.clear()
    const tokens = await login({ username: 'admin@ifpb.edu.br', password: 'senha' })

    salvarTokens(tokens)

    expect(tokensAtuais()).toEqual({ token: 'access-login', refreshToken: 'refresh-login' })
    expect(chamadasRefresh).toBe(0)
  })

  it('envia o refresh token no corpo e recebe o par rotacionado', async () => {
    const tokens = await renovarSessao('refresh-antigo')

    expect(tokens).toEqual({ token: 'access-rotacionado', refreshToken: 'refresh-rotacionado' })
    expect(chamadasRefresh).toBe(1)
  })

  it('renova a sessão, persiste o par rotacionado e repete a chamada original', async () => {
    const response = await http.get('/recurso-protegido')

    expect(response.data).toEqual({ ok: true })
    expect(chamadasRefresh).toBe(1)
    expect(chamadasPrivadas).toBe(2)
    expect(tokensAtuais()).toEqual({
      token: 'access-rotacionado',
      refreshToken: 'refresh-rotacionado',
    })
  })

  it('não entra em loop se a chamada repetida também retornar 401', async () => {
    sempreUnauthorized = true
    aoRenovar = async (config) =>
      resposta(config, { token: 'access-rotacionado', refreshToken: 'refresh-rotacionado' })

    await expect(http.get('/sempre-401')).rejects.toMatchObject({ response: { status: 401 } })

    expect(chamadasRefresh).toBe(1)
    expect(chamadasPrivadas).toBe(2)
    expect(tokensAtuais()).toEqual({ token: null, refreshToken: null })
    expect(navegarParaLogin).toHaveBeenCalledOnce()
  })

  it('compartilha uma renovação entre respostas 401 simultâneas', async () => {
    let liberarRefresh: (() => void) | undefined
    aoRenovar = (config) =>
      new Promise((resolve) => {
        liberarRefresh = () =>
          resolve(resposta(config, { token: 'access-rotacionado', refreshToken: 'refresh-rotacionado' }))
      })

    const respostas = Promise.all([
      http.get('/recurso-a'),
      http.get('/recurso-b'),
    ])
    await vi.waitFor(() => expect(chamadasPrivadas).toBe(2))
    await vi.waitFor(() => expect(chamadasRefresh).toBe(1))
    liberarRefresh?.()

    const resultados = await respostas
    expect(resultados.map(({ data }) => data)).toEqual([{ ok: true }, { ok: true }])
    expect(chamadasRefresh).toBe(1)
    expect(chamadasPrivadas).toBe(4)
  })

  it('limpa a sessão e redireciona quando o refresh responde 401', async () => {
    aoRenovar = async (config) => erroHttp(config, 401)

    await expect(http.get('/refresh-revogado')).rejects.toMatchObject({ response: { status: 401 } })

    expect(tokensAtuais()).toEqual({ token: null, refreshToken: null })
    expect(navegarParaLogin).toHaveBeenCalledOnce()
    expect(chamadasPrivadas).toBe(1)
  })

  it.each([
    ['falha de rede', undefined],
    ['resposta 5xx', 503],
  ])('preserva a sessão diante de %s na renovação', async (_descricao, status) => {
    aoRenovar = async (config) => {
      if (status === undefined) {
        throw new axios.AxiosError('Network Error', 'ERR_NETWORK', config)
      }
      return erroHttp(config, status)
    }

    await expect(http.get('/refresh-indisponivel')).rejects.toBeDefined()

    expect(tokensAtuais()).toEqual({ token: 'access-antigo', refreshToken: 'refresh-antigo' })
    expect(navegarParaLogin).not.toHaveBeenCalled()
    expect(chamadasRefresh).toBe(1)
  })

  it('conclui o logout local mesmo se a revogação no servidor falhar', async () => {
    statusLogout = 503

    await finalizarSessao('refresh-antigo')

    expect(chamadasLogout).toBe(1)
    expect(tokensAtuais()).toEqual({ token: null, refreshToken: null })
    expect(navegarParaLogin).not.toHaveBeenCalled()
  })

  it('reutiliza o token rotacionado quando uma resposta 401 antiga chega atrasada', async () => {
    const respostaAtrasada = http.get('/recurso-atrasado')

    await vi.waitFor(() => expect(chamadasPrivadas).toBe(1))

    const requisicaoQueRenova = http.get('/recurso-protegido')

    await vi.waitFor(() => expect(chamadasRefresh).toBe(1))

    const respostaQueRenova = await requisicaoQueRenova

    expect(respostaQueRenova.data).toEqual({ ok: true })
    expect(chamadasRefresh).toBe(1)

    liberarRespostaAtrasada?.()

    const respostaRecuperada = await respostaAtrasada

    expect(respostaRecuperada.data).toEqual({ ok: true })
    expect(chamadasRefresh).toBe(1)
    expect(chamadasPrivadas).toBe(4)
    expect(tokensAtuais()).toEqual({
      token: 'access-rotacionado',
      refreshToken: 'refresh-rotacionado',
    })
  })

  it('nao sobrescreve tokens substituidos enquanto a renovacao esta em andamento', async () => {
    let liberarRefresh: (() => void) | undefined

    aoRenovar = (config) =>
      new Promise((resolve) => {
        liberarRefresh = () =>
          resolve(resposta(config, {
            token: 'access-rotacionado',
            refreshToken: 'refresh-rotacionado',
          }))
      })

    const requisicao = http.get('/recurso-protegido')

    await vi.waitFor(() => expect(chamadasRefresh).toBe(1))

    localStorageMock.set('token', 'access-outra-sessao')
    localStorageMock.set('refreshToken', 'refresh-outra-sessao')

    liberarRefresh?.()

    await expect(requisicao).rejects.toMatchObject({
      response: { status: 401 },
    })

    expect(tokensAtuais()).toEqual({
      token: 'access-outra-sessao',
      refreshToken: 'refresh-outra-sessao',
    })
    expect(navegarParaLogin).not.toHaveBeenCalled()
    expect(chamadasRefresh).toBe(1)
    expect(chamadasPrivadas).toBe(1)
  })
})
