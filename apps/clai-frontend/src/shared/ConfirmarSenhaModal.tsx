import { useEffect, useId, useRef, useState, type FormEvent } from 'react'
import { LockKeyhole, X } from 'lucide-react'

interface ConfirmarSenhaModalProps {
  aberto: boolean
  titulo?: string
  descricao?: string
  carregando?: boolean
  erro?: string | null
  onConfirmar: (senha: string) => void | Promise<void>
  onFechar: () => void
}

export function ConfirmarSenhaModal({
  aberto,
  titulo = 'Confirmar sua senha',
  descricao = 'Para realizar esta operação, informe a senha da sua conta.',
  carregando = false,
  erro = null,
  onConfirmar,
  onFechar,
}: ConfirmarSenhaModalProps) {
  const [senha, setSenha] = useState('')
  const campoSenhaRef = useRef<HTMLInputElement>(null)
  const identificador = useId()
  const tituloId = `${identificador}-titulo`
  const descricaoId = `${identificador}-descricao`
  const campoSenhaId = `${identificador}-senha`

  function handleFechar() {
    if (carregando) return
    setSenha('')
    onFechar()
  }

  useEffect(() => {
    if (!aberto) return

    campoSenhaRef.current?.focus()

    function tratarTecla(event: KeyboardEvent) {
      if (event.key === 'Escape' && !carregando) {
        setSenha('')
        onFechar()
      }
    }

    document.addEventListener('keydown', tratarTecla)

    return () => {
      document.removeEventListener('keydown', tratarTecla)
    }
  }, [aberto, carregando, onFechar])

  if (!aberto) return null

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!senha.trim() || carregando) return

    await onConfirmar(senha)
    setSenha('')
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) {
          handleFechar()
        }
      }}
    >
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby={tituloId}
        aria-describedby={descricaoId}
        className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-xl"
      >
        <header className="mb-5 flex items-start justify-between gap-4">
          <div className="flex items-center gap-3">
            <span className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
              <LockKeyhole className="size-5" aria-hidden="true" />
            </span>

            <div>
              <h2 id={tituloId} className="text-base font-bold text-slate-900">
                {titulo}
              </h2>
              <p id={descricaoId} className="mt-1 text-sm text-slate-600">
                {descricao}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={handleFechar}
            disabled={carregando}
            aria-label="Fechar confirmação de senha"
            className="rounded-lg p-1.5 text-slate-500 transition hover:bg-slate-100 hover:text-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <X className="size-5" aria-hidden="true" />
          </button>
        </header>

        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label
              htmlFor={campoSenhaId}
              className="mb-1.5 block text-sm font-semibold text-slate-700"
            >
              Senha da sua conta
            </label>

            <input
              ref={campoSenhaRef}
              id={campoSenhaId}
              name="senha"
              type="password"
              autoComplete="current-password"
              value={senha}
              onChange={(event) => setSenha(event.target.value)}
              disabled={carregando}
              required
              autoFocus
              className="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-200 disabled:bg-slate-100"
              placeholder="Digite sua senha"
            />
          </div>

          {erro && (
            <p role="alert" className="text-sm font-medium text-red-700">
              {erro}
            </p>
          )}

          <footer className="flex justify-end gap-2 border-t border-slate-100 pt-4">
            <button
              type="button"
              onClick={handleFechar}
              disabled={carregando}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
            >
              Cancelar
            </button>

            <button
              type="submit"
              disabled={carregando || !senha.trim()}
              className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {carregando ? 'Confirmando...' : 'Confirmar'}
            </button>
          </footer>
        </form>
      </section>
    </div>
  )
}
