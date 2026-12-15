import { ChevronLeft, ChevronRight } from 'lucide-react'

const OPCOES_TAMANHO_PADRAO = [5, 10, 20]

function janelaDePaginas(atual: number, total: number, tamanho = 5): number[] {
  const inicio = Math.max(1, Math.min(atual - 2, total - tamanho + 1))
  const fim = Math.min(total, inicio + tamanho - 1)
  return Array.from({ length: fim - inicio + 1 }, (_, i) => inicio + i)
}

export interface PaginacaoProps {
  paginaAtual: number
  totalPaginas: number
  totalItens: number
  itensNaPagina: number
  tamanhoPagina: number
  rotuloSingular: string
  rotuloPlural: string
  opcoesTamanho?: number[]
  ariaLabel?: string
  onMudarPagina: (pagina: number) => void
  onMudarTamanho?: (tamanho: number) => void
}

export function Paginacao({
  paginaAtual,
  totalPaginas,
  totalItens,
  itensNaPagina,
  tamanhoPagina,
  rotuloSingular,
  rotuloPlural,
  opcoesTamanho = OPCOES_TAMANHO_PADRAO,
  ariaLabel = 'Paginação',
  onMudarPagina,
  onMudarTamanho,
}: PaginacaoProps) {
  const totalPaginasSeguro = Math.max(1, totalPaginas)

  return (
    <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 px-4 py-3.5">
      <div className="flex flex-wrap items-center gap-4">
        <p className="text-sm text-slate-600">
          Mostrando {itensNaPagina} de {totalItens}{' '}
          {totalItens === 1 ? rotuloSingular : rotuloPlural}
        </p>

        {onMudarTamanho && (
          <label className="flex items-center gap-2 text-sm text-slate-600">
            <span>Itens por página:</span>
            <select
              value={tamanhoPagina}
              onChange={(e) => onMudarTamanho(Number(e.target.value))}
              className="h-9 rounded-lg border border-slate-300 bg-white px-2 text-sm text-slate-700 focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-600/30"
            >
              {opcoesTamanho.map((opcao) => (
                <option key={opcao} value={opcao}>
                  {opcao}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>

      <nav aria-label={ariaLabel} className="flex items-center gap-1.5">
        <button
          type="button"
          onClick={() => onMudarPagina(paginaAtual - 1)}
          disabled={paginaAtual <= 1}
          aria-label="Página anterior"
          className="flex size-9 items-center justify-center rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 disabled:cursor-not-allowed disabled:opacity-40"
        >
          <ChevronLeft className="size-5" aria-hidden="true" />
        </button>

        {janelaDePaginas(paginaAtual, totalPaginasSeguro).map((numero) => (
          <button
            key={numero}
            type="button"
            onClick={() => onMudarPagina(numero)}
            aria-label={`Página ${numero}`}
            aria-current={numero === paginaAtual ? 'page' : undefined}
            className={`size-9 rounded-lg border text-sm font-medium focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 ${
              numero === paginaAtual
                ? 'border-blue-600 bg-blue-600 text-white'
                : 'border-slate-300 text-slate-700 hover:bg-slate-50'
            }`}
          >
            {numero}
          </button>
        ))}

        <button
          type="button"
          onClick={() => onMudarPagina(paginaAtual + 1)}
          disabled={paginaAtual >= totalPaginasSeguro}
          aria-label="Próxima página"
          className="flex size-9 items-center justify-center rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 disabled:cursor-not-allowed disabled:opacity-40"
        >
          <ChevronRight className="size-5" aria-hidden="true" />
        </button>
      </nav>
    </div>
  )
}
