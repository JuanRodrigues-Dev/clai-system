import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { alternarTema, aplicarTema, inicializarTema, obterTemaSalvo } from './theme'

describe('gerenciamento de tema (Modo Claro / Modo Escuro)', () => {
  const storage = new Map<string, string>()
  const classes = new Set<string>()
  const dataset: Record<string, string> = {}

  beforeEach(() => {
    storage.clear()
    classes.clear()
    delete dataset.theme

    vi.stubGlobal('localStorage', {
      getItem: (chave: string) => storage.get(chave) ?? null,
      setItem: (chave: string, valor: string) => {
        storage.set(chave, valor)
      },
      removeItem: (chave: string) => {
        storage.delete(chave)
      },
    })

    vi.stubGlobal('document', {
      documentElement: {
        dataset,
        classList: {
          toggle: (classe: string, forcar?: boolean) => {
            const deveAdicionar = forcar ?? !classes.has(classe)
            if (deveAdicionar) {
              classes.add(classe)
            } else {
              classes.delete(classe)
            }
            return deveAdicionar
          },
          contains: (classe: string) => classes.has(classe),
        },
      },
    })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('retorna light por padrão quando não há preferência salva', () => {
    expect(obterTemaSalvo()).toBe('light')
    expect(inicializarTema()).toBe('light')
    expect(classes.has('dark')).toBe(false)
  })

  it('aplica e persiste o modo escuro no localStorage e no documentElement', () => {
    aplicarTema('dark')

    expect(obterTemaSalvo()).toBe('dark')
    expect(classes.has('dark')).toBe(true)
    expect(dataset.theme).toBe('dark')
  })

  it('alterna entre light e dark e restaura a preferência na inicialização', () => {
    expect(alternarTema()).toBe('dark')
    expect(classes.has('dark')).toBe(true)

    classes.clear()
    expect(inicializarTema()).toBe('dark')
    expect(classes.has('dark')).toBe(true)

    expect(alternarTema()).toBe('light')
    expect(classes.has('dark')).toBe(false)
  })
})
