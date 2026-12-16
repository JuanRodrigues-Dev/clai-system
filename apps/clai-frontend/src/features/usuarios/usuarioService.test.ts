import type { AxiosAdapter } from 'axios'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { http } from '../../api/http'
import { usuarioService } from './usuarioService'


const armazenamento = new Map<string, string>()
const adapterOriginal = http.defaults.adapter
let ultimaChamada: { url?: string; method?: string; data?: unknown }

const usuario = {
  id: 7,
  email: 'admin@ifpb.edu.br',
  ativo: false,
  roles: ['ADMIN'],
}

const adapter: AxiosAdapter = async (config) => {
  ultimaChamada = {
    url: config.url,
    method: config.method,
    data: config.data,
  }

  return {
    data: usuario,
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  }
}

describe('usuarioService.alterarStatus', () => {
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

  it('envia a senha ao inativar um usuario', async () => {
    const resultado = await usuarioService.alterarStatus(7, false, ' senha usuario ')

    expect(ultimaChamada).toMatchObject({
      url: '/usuarios/7/status',
      method: 'patch',
    })
    expect(JSON.parse(String(ultimaChamada.data))).toEqual({
      ativo: false,
      senha: ' senha usuario ',
    })
    expect(resultado).toEqual(usuario)
  })

  it('omite a senha ao reativar um usuario', async () => {
    await usuarioService.alterarStatus(7, true)

    expect(JSON.parse(String(ultimaChamada.data))).toEqual({ ativo: true })
  })
})