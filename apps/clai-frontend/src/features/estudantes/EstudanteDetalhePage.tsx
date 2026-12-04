import { useCallback, useEffect, useState } from 'react'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import {
  ArrowLeft,
  BookOpenCheck,
  CalendarClock,
  ChevronRight,
  ClipboardCheck,
  ClipboardList,
  FileText,
  GraduationCap,
  Hash,
  LoaderCircle,
  Lock,
  Pencil,
  ShieldCheck,
  User,
} from 'lucide-react'
import type { Estudante } from '../../types/estudante'
import type { AcompanhamentoResponse } from '../../types/acompanhamento'
import type { PerfilUsuario } from '../../types/auth'
import { buscarEstudantePorMatricula } from './estudanteService'
import { acompanhamentoService } from '../acompanhamento/acompanhamentoService'
import { obterPerfilLogado } from '../auth/authService'
import { possuiAlgumaRole, possuiRoleAdmin } from '../../shared/roleLabels'
import { EstudoCasoTab } from '../estudo-caso/EstudoCasoTab'
import { AcompanhamentoAtendimentosTab } from '../acompanhamento/AcompanhamentoAtendimentosTab'
import { DocumentosPedagogicosTab } from '../documentos/DocumentosPedagogicosTab'
import { AuditoriaProntuarioTab } from '../auditoria/AuditoriaProntuarioTab'

type AbaProntuario = 'estudo-caso' | 'acompanhamento' | 'documentos' | 'auditoria'

interface EtapaFluxoProntuario {
  numero: number
  fase: string
  titulo: string
  descricao: string
  abaDestino: AbaProntuario
  ancoraId?: string
}

const FASES_PRONTUARIO: EtapaFluxoProntuario[] = [
  {
    numero: 1,
    fase: 'Fase 01',
    titulo: 'Identificação / Estudo de Caso',
    descricao: 'Triagem inicial e síntese multiprofissional',
    abaDestino: 'estudo-caso',
  },
  {
    numero: 2,
    fase: 'Fase 02',
    titulo: 'Acompanhamento / Plano de Ação',
    descricao: 'Ciclo contínuo, atendimentos e diretrizes',
    abaDestino: 'acompanhamento',
  },
  {
    numero: 3,
    fase: 'Fase 03',
    titulo: 'PEI & PEAs',
    descricao: 'Adaptação curricular por disciplina',
    abaDestino: 'documentos',
    ancoraId: 'titulo-pei-pea',
  },
  {
    numero: 4,
    fase: 'Fase 04',
    titulo: 'RAI Docente',
    descricao: 'Parecer avaliativo periódico dos docentes',
    abaDestino: 'documentos',
    ancoraId: 'titulo-pei-pea',
  },
]

function normalizarAba(valor: string | null): AbaProntuario {
  if (valor === 'acompanhamento' || valor === 'documentos' || valor === 'auditoria') {
    return valor
  }
  return 'estudo-caso'
}

export default function EstudanteDetalhePage() {
  const { matricula } = useParams<{ matricula: string }>()
  const [searchParams, setSearchParams] = useSearchParams()
  const [estudante, setEstudante] = useState<Estudante | null>(null)
  const [acompanhamento, setAcompanhamento] = useState<AcompanhamentoResponse | null>(null)
  const [perfil, setPerfil] = useState<PerfilUsuario | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true
    obterPerfilLogado()
      .then((dados) => {
        if (ativo) setPerfil(dados)
      })
      .catch(() => {})
    return () => {
      ativo = false
    }
  }, [])

  const isAdmin = perfil ? possuiRoleAdmin(perfil.roles) : false
  const podeGerirProntuario = perfil
    ? possuiAlgumaRole(perfil.roles, ['ROLE_ADMIN', 'ROLE_CLAI', 'ROLE_PEDAGOGICO'])
    : true
  const podeRegistrarRai = perfil
    ? possuiAlgumaRole(perfil.roles, ['ROLE_ADMIN', 'ROLE_CLAI', 'ROLE_PROFESSOR'])
    : true

  const abaParam = searchParams.get('aba')
  const faseParam = searchParams.get('fase')
  const abaBruta = abaParam
    ? normalizarAba(abaParam)
    : podeGerirProntuario
      ? 'estudo-caso'
      : 'documentos'
  const abaAtiva: AbaProntuario = abaBruta === 'auditoria' && !isAdmin ? 'estudo-caso' : abaBruta

  const faseAtiva =
    abaAtiva === 'estudo-caso'
      ? 1
      : abaAtiva === 'acompanhamento'
        ? 2
        : abaAtiva === 'documentos'
          ? faseParam === '4'
            ? 4
            : 3
          : 0

  function selecionarAba(novaAba: AbaProntuario) {
    setSearchParams({ aba: novaAba }, { replace: true })
  }

  function selecionarEtapaStepper(etapa: EtapaFluxoProntuario) {
    const params: Record<string, string> = { aba: etapa.abaDestino }
    if (etapa.abaDestino === 'documentos') {
      params.fase = String(etapa.numero)
    }
    setSearchParams(params, { replace: true })

    if (etapa.ancoraId) {
      window.setTimeout(() => {
        document
          .getElementById(etapa.ancoraId as string)
          ?.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }, 120)
    }
  }

  const carregarAcompanhamento = useCallback(async () => {
    if (!matricula) return
    try {
      const acomp = await acompanhamentoService.buscarPorMatricula(matricula)
      setAcompanhamento(acomp)
    } catch {
      setAcompanhamento(null)
    }
  }, [matricula])

  const carregarEstudante = useCallback(async () => {
    if (!matricula) return
    setCarregando(true)
    setErro('')
    try {
      const [dados, acomp] = await Promise.all([
        buscarEstudantePorMatricula(matricula),
        acompanhamentoService.buscarPorMatricula(matricula).catch(() => null),
      ])
      setEstudante(dados)
      setAcompanhamento(acomp)
    } catch {
      setErro('Não foi possível carregar os dados do estudante.')
    } finally {
      setCarregando(false)
    }
  }, [matricula])

  useEffect(() => {
    carregarEstudante()
  }, [carregarEstudante])

  const somenteLeitura =
    acompanhamento !== null && acompanhamento.status !== 'EM_ANDAMENTO'

  if (carregando) {
    return (
      <div
        role="status"
        className="flex flex-col items-center gap-2 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm"
      >
        <LoaderCircle className="size-8 animate-spin text-blue-600" aria-hidden="true" />
        <p className="font-semibold text-slate-800">Carregando prontuário do estudante…</p>
      </div>
    )
  }

  if (erro || !estudante) {
    return (
      <div className="space-y-4">
        <Link
          to="/estudantes"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-slate-900"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          Voltar para a lista de estudantes
        </Link>

        <div
          role="alert"
          className="flex flex-col items-center gap-3 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm"
        >
          <p className="font-semibold text-red-700">
            {erro || 'Estudante não encontrado.'}
          </p>
          <button
            type="button"
            onClick={carregarEstudante}
            className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Tentar novamente
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 print:hidden">
        <Link
          to="/estudantes"
          className="inline-flex items-center gap-1.5 rounded-lg text-sm font-medium text-slate-600 hover:text-slate-900 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          Voltar para a lista de estudantes
        </Link>

        {!somenteLeitura && (
          <Link
            to={`/estudantes/${encodeURIComponent(estudante.matricula)}/editar`}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600"
          >
            <Pencil className="size-3.5" aria-hidden="true" />
            Editar dados cadastrais
          </Link>
        )}
      </div>

      {somenteLeitura && (
        <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs text-amber-900 print:hidden">
          <div className="flex items-center gap-2.5">
            <Lock className="size-4 shrink-0 text-amber-700" aria-hidden="true" />
            <span>
              <strong>Prontuário em modo somente leitura:</strong> o ciclo de acompanhamento deste
              estudante está encerrado/pausado. Reabra o ciclo na aba{' '}
              <strong>Acompanhamento e Atendimentos</strong> para voltar a editar dados ou
              documentos.
            </span>
          </div>
          {abaAtiva !== 'acompanhamento' && (
            <button
              type="button"
              onClick={() => selecionarAba('acompanhamento')}
              className="rounded-lg border border-amber-300 bg-white px-3 py-1.5 font-semibold text-amber-900 transition hover:bg-amber-100"
            >
              Ir para Acompanhamento
            </button>
          )}
        </div>
      )}

      {/* Cabeçalho Institucional do Prontuário */}
      <section
        aria-labelledby="titulo-prontuario-estudante"
        className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
      >
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-5">
          <div className="flex items-center gap-4">
            <div className="flex size-14 shrink-0 items-center justify-center rounded-full bg-blue-600 text-white">
              <User className="size-7" aria-hidden="true" />
            </div>
            <div>
              <h2 id="titulo-prontuario-estudante" className="text-xl font-bold text-slate-900">
                {estudante.nome}
              </h2>
              <p className="mt-0.5 text-sm text-slate-600">
                Prontuário de Acompanhamento Pedagógico e Inclusivo — CLAI
              </p>
            </div>
          </div>

          <span
            className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${
              estudante.ativo !== false
                ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                : 'bg-slate-100 text-slate-600 border border-slate-200'
            }`}
          >
            {estudante.ativo !== false ? 'Estudante Ativo' : 'Estudante Inativo'}
          </span>
        </div>

        <dl className="mt-5 grid gap-4 sm:grid-cols-3">
          <div className="rounded-lg border border-slate-100 bg-slate-50/70 p-3.5">
            <dt className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-slate-500">
              <Hash className="size-3.5 text-blue-600" aria-hidden="true" />
              Matrícula
            </dt>
            <dd className="mt-1 font-semibold text-slate-900">{estudante.matricula}</dd>
          </div>

          <div className="rounded-lg border border-slate-100 bg-slate-50/70 p-3.5">
            <dt className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-slate-500">
              <GraduationCap className="size-3.5 text-blue-600" aria-hidden="true" />
              Curso
            </dt>
            <dd className="mt-1 font-semibold text-slate-900">{estudante.curso}</dd>
          </div>

          <div className="rounded-lg border border-slate-100 bg-slate-50/70 p-3.5">
            <dt className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-slate-500">
              <ClipboardList className="size-3.5 text-blue-600" aria-hidden="true" />
              Origem da Identificação
            </dt>
            <dd className="mt-1 font-semibold text-slate-900">{estudante.origemIdentificacao}</dd>
          </div>
        </dl>
      </section>

      {/* Stepper Visual Regulatório das Fases 01 a 04 */}
      <nav
        aria-label="Fluxo regulatório do prontuário (Fases 01 a 04)"
        className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm print:hidden"
      >
        <ol className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {FASES_PRONTUARIO.map((etapa, indice) => {
            const ativa = faseAtiva === etapa.numero
            const anterior = faseAtiva > etapa.numero
            const IconeEtapa =
              etapa.numero === 1
                ? ClipboardList
                : etapa.numero === 2
                  ? CalendarClock
                  : etapa.numero === 3
                    ? BookOpenCheck
                    : ClipboardCheck

            return (
              <li key={etapa.numero} className="relative flex items-stretch">
                <button
                  type="button"
                  aria-current={ativa ? 'step' : undefined}
                  onClick={() => selecionarEtapaStepper(etapa)}
                  className={`flex w-full items-start gap-3 rounded-lg border p-3 text-left transition focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 ${
                    ativa
                      ? 'border-blue-600 bg-blue-50/70 ring-1 ring-blue-600/20'
                      : anterior
                        ? 'border-blue-200 bg-slate-50/80 hover:border-blue-300 hover:bg-blue-50/40'
                        : 'border-slate-200 bg-white hover:border-blue-300 hover:bg-slate-50'
                  }`}
                >
                  <span
                    className={`flex size-8 shrink-0 items-center justify-center rounded-full text-xs font-bold ${
                      ativa
                        ? 'bg-blue-600 text-white'
                        : anterior
                          ? 'bg-blue-100 text-blue-700'
                          : 'bg-slate-100 text-slate-600'
                    }`}
                  >
                    0{etapa.numero}
                  </span>

                  <span className="min-w-0 flex-1">
                    <span className="flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-blue-700">
                      <IconeEtapa className="size-3.5 shrink-0" aria-hidden="true" />
                      {etapa.fase}
                    </span>
                    <span className="mt-0.5 block text-sm font-bold text-slate-900">
                      {etapa.titulo}
                    </span>
                    <span className="mt-0.5 block text-xs text-slate-600">
                      {etapa.descricao}
                    </span>
                  </span>
                </button>

                {indice < FASES_PRONTUARIO.length - 1 && (
                  <ChevronRight
                    className="pointer-events-none absolute -right-2.5 top-1/2 z-10 hidden size-4 -translate-y-1/2 rounded-full bg-white text-slate-400 lg:block"
                    aria-hidden="true"
                  />
                )}
              </li>
            )
          })}
        </ol>
      </nav>

      {/* Navegação por Abas do Prontuário */}
      <div className="border-b border-slate-200 print:hidden">
        <nav aria-label="Abas do prontuário do estudante" className="-mb-px flex flex-wrap gap-2">
          <button
            type="button"
            role="tab"
            aria-selected={abaAtiva === 'estudo-caso'}
            onClick={() => selecionarAba('estudo-caso')}
            className={`inline-flex items-center gap-2 border-b-2 px-4 py-3 text-sm font-semibold transition focus:outline-none ${
              abaAtiva === 'estudo-caso'
                ? 'border-blue-600 text-blue-600'
                : 'border-transparent text-slate-600 hover:border-slate-300 hover:text-slate-900'
            }`}
          >
            <ClipboardList className="size-4" aria-hidden="true" />
            Estudo de Caso (Fase 01/02)
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={abaAtiva === 'acompanhamento'}
            onClick={() => selecionarAba('acompanhamento')}
            className={`inline-flex items-center gap-2 border-b-2 px-4 py-3 text-sm font-semibold transition focus:outline-none ${
              abaAtiva === 'acompanhamento'
                ? 'border-blue-600 text-blue-600'
                : 'border-transparent text-slate-600 hover:border-slate-300 hover:text-slate-900'
            }`}
          >
            <CalendarClock className="size-4" aria-hidden="true" />
            Acompanhamento e Atendimentos
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={abaAtiva === 'documentos'}
            onClick={() => selecionarAba('documentos')}
            className={`inline-flex items-center gap-2 border-b-2 px-4 py-3 text-sm font-semibold transition focus:outline-none ${
              abaAtiva === 'documentos'
                ? 'border-blue-600 text-blue-600'
                : 'border-transparent text-slate-600 hover:border-slate-300 hover:text-slate-900'
            }`}
          >
            <FileText className="size-4" aria-hidden="true" />
            Documentos Pedagógicos
          </button>

          {isAdmin && (
            <button
              type="button"
              role="tab"
              aria-selected={abaAtiva === 'auditoria'}
              onClick={() => selecionarAba('auditoria')}
              className={`inline-flex items-center gap-2 border-b-2 px-4 py-3 text-sm font-semibold transition focus:outline-none ${
                abaAtiva === 'auditoria'
                  ? 'border-blue-600 text-blue-600'
                  : 'border-transparent text-slate-600 hover:border-slate-300 hover:text-slate-900'
              }`}
            >
              <ShieldCheck className="size-4" aria-hidden="true" />
              Auditoria
            </button>
          )}
        </nav>
      </div>

      {/* Conteúdo da Aba Selecionada */}
      <div role="tabpanel">
        {abaAtiva === 'estudo-caso' && (
          <EstudoCasoTab
            matricula={estudante.matricula}
            nomeEstudante={estudante.nome}
            cursoEstudante={estudante.curso}
            somenteLeitura={somenteLeitura || !podeGerirProntuario}
            onIrParaDocumentos={() => selecionarAba('documentos')}
          />
        )}

        {abaAtiva === 'acompanhamento' && (
          <AcompanhamentoAtendimentosTab
            matricula={estudante.matricula}
            nomeEstudante={estudante.nome}
            onStatusAlterado={() => void carregarAcompanhamento()}
            onIrParaDocumentos={() => selecionarAba('documentos')}
          />
        )}

        {abaAtiva === 'documentos' && (
          <DocumentosPedagogicosTab
            matricula={estudante.matricula}
            nomeEstudante={estudante.nome}
            cursoEstudante={estudante.curso}
            somenteLeitura={somenteLeitura}
            podeEditarDocumentos={podeGerirProntuario}
            podeRegistrarRai={podeRegistrarRai}
          />
        )}

        {abaAtiva === 'auditoria' && isAdmin && (
          <AuditoriaProntuarioTab
            matricula={estudante.matricula}
            nomeEstudante={estudante.nome}
          />
        )}
      </div>
    </div>
  )
}
