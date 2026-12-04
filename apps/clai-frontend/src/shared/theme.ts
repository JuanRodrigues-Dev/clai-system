export type TemaAplicacao = 'light' | 'dark'

const CHAVE_TEMA_STORAGE = 'clai:tema'

export function obterTemaSalvo(): TemaAplicacao {
  try {
    if (typeof localStorage !== 'undefined') {
      const valor = localStorage.getItem(CHAVE_TEMA_STORAGE)
      if (valor === 'dark' || valor === 'light') {
        return valor
      }
    }
  } catch {
    // fallback seguro caso localStorage esteja indisponível
  }
  return 'light'
}

export function aplicarTema(tema: TemaAplicacao): void {
  try {
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem(CHAVE_TEMA_STORAGE, tema)
    }
  } catch {
    // mantém aplicação visual no DOM mesmo sem persistência
  }

  if (typeof document !== 'undefined' && document.documentElement) {
    document.documentElement.classList.toggle('dark', tema === 'dark')
    document.documentElement.dataset.theme = tema
  }

  if (typeof window !== 'undefined' && typeof window.dispatchEvent === 'function') {
    window.dispatchEvent(new CustomEvent('clai:tema-alterado', { detail: tema }))
  }
}

export function alternarTema(): TemaAplicacao {
  const proximo: TemaAplicacao = obterTemaSalvo() === 'dark' ? 'light' : 'dark'
  aplicarTema(proximo)
  return proximo
}

export function inicializarTema(): TemaAplicacao {
  const tema = obterTemaSalvo()
  if (typeof document !== 'undefined' && document.documentElement) {
    document.documentElement.classList.toggle('dark', tema === 'dark')
    document.documentElement.dataset.theme = tema
  }
  return tema
}
