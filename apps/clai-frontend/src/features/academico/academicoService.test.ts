import type { AxiosAdapter } from 'axios'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { http } from '../../api/http'
import { alterarStatusCurso, alterarStatusDisciplina } from './academicoService'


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

describe('alterar status academico', () => {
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

  it('envia a senha ao inativar um curso', async () => {
    await alterarStatusCurso(12, false, 'senha curso')

    expect(ultimaChamada).toMatchObject({
      url: '/cursos/12',
      method: 'patch',
    })
    expect(JSON.parse(String(ultimaChamada.data))).toEqual({
      ativo: false,
      senha: 'senha curso',
    })
  })

  it('omite a senha ao reativar um curso', async () => {
    await alterarStatusCurso(12, true)

    expect(JSON.parse(String(ultimaChamada.data))).toEqual({ ativo: true })
  })

  it('envia a senha ao inativar uma disciplina', async () => {
    await alterarStatusDisciplina(25, false, 'senha disciplina')

    expect(ultimaChamada).toMatchObject({
      url: '/disciplinas/25',
      method: 'patch',
    })
    expect(JSON.parse(String(ultimaChamada.data))).toEqual({
      ativo: false,
      senha: 'senha disciplina',
    })
  })

  it('omite a senha ao reativar uma disciplina', async () => {
    await alterarStatusDisciplina(25, true)

    expect(JSON.parse(String(ultimaChamada.data))).toEqual({ ativo: true })
  })
})