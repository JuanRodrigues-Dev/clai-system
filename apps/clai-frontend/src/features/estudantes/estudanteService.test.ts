import type { AxiosAdapter } from 'axios'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { http } from '../../api/http'
import { inativarEstudante } from './estudanteService'


const armazenamento = new Map<string, string>()
const adapterOriginal = http.defaults.adapter
let ultimaChamada: { url?: string; method?: string; data?: unknown }

const adapter: AxiosAdapter = async (config) => {
  ultimaChamada = {
    url: config.url,
    method: config.method,
    data: config.data,
  }

  return {
    data: {},
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  }
}

describe('inativarEstudante', () => {
  beforeEach(() => {
    armazenamento.clear()
    vi.stubGlobal('localStorage', {
      getItem: (key: string) => armazenamento.get(key) ?? null,
      setItem: (key: string, value: string) => armazenamento.set(key, value),
      removeItem: (key: string) => armazenamento.delete(key),
    })
    ultimaChamada = {}
    http.defaults.adapter = adapter
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    http.defaults.adapter = adapterOriginal
  })

  it('envia a senha na inativacao do estudante', async () => {
    await inativarEstudante('2026001', ' senha segura ')

    expect(ultimaChamada).toMatchObject({
      url: '/alunos/2026001',
      method: 'patch',
    })
    expect(JSON.parse(String(ultimaChamada.data))).toEqual({
      ativo: false,
      senha: ' senha segura ',
    })
  })
})