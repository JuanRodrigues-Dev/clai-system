import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  AlertTriangle,
  ArrowRight,
  CalendarCheck2,
  ClipboardList,
  GraduationCap,
  LoaderCircle,
  Plus,
  RefreshCw,
  ShieldCheck,
  Users,
} from 'lucide-react';
import {
  dashboardService,
  type AlertaEvasaoItem,
  type DashboardMetricas,
} from './dashboardService';
import { listarEstudantes } from '../estudantes/estudanteService';
import { Paginacao } from '../../shared/Paginacao';

const acoesRapidas = [
  {
    to: '/estudantes/novo',
    titulo: 'Cadastrar Estudante',
    descricao: 'Registre um novo estudante identificado pela CLAI',
    icon: Plus,
  },
  {
    to: '/prontuarios',
    titulo: 'Central de Prontuários',
    descricao: 'Acesse Estudo de Caso, Acompanhamento, Plano de Ação, PEI e RAI',
    icon: ClipboardList,
  },
  {
    to: '/informacoes-academicas',
    titulo: 'Cursos e Disciplinas',
    descricao: 'Gerencie os cursos e disciplinas do campus para os PEAs',
    icon: GraduationCap,
  },
  {
    to: '/auditoria',
    titulo: 'Trilha de Auditoria (LGPD)',
    descricao: 'Consulte o registro imutável de acessos e alterações',
    icon: ShieldCheck,
  },
];

function formatarDataCurta(iso: string | null): string {
  if (!iso) return 'Nenhum atendimento registrado';
  const partes = iso.slice(0, 10).split('-');
  if (partes.length === 3) {
    return `${partes[2]}/${partes[1]}/${partes[0]}`;
  }
  return iso;
}

export default function InicioPage() {
  const [metricas, setMetricas] = useState<DashboardMetricas | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(false);

  const [alertas, setAlertas] = useState<AlertaEvasaoItem[]>([]);
  const [paginaAlertas, setPaginaAlertas] = useState(1);
  const [tamanhoAlertas, setTamanhoAlertas] = useState(10);
  const [totalAlertas, setTotalAlertas] = useState(0);
  const [totalPaginasAlertas, setTotalPaginasAlertas] = useState(1);
  const [carregandoAlertas, setCarregandoAlertas] = useState(true);

  const carregarAlertas = useCallback(async () => {
    setCarregandoAlertas(true);
    try {
      const pagina = await dashboardService.listarAlertasPaginado(paginaAlertas, tamanhoAlertas);
      setAlertas(pagina.itens);
      setTotalAlertas(pagina.total);
      setTotalPaginasAlertas(pagina.totalPaginas);
    } catch {
      setAlertas([]);
      setTotalAlertas(0);
      setTotalPaginasAlertas(1);
    } finally {
      setCarregandoAlertas(false);
    }
  }, [paginaAlertas, tamanhoAlertas]);

  const carregarDashboard = useCallback(async () => {
    setCarregando(true);
    setErro(false);
    try {
      const dados = await dashboardService.obterMetricas();
      setMetricas(dados);
    } catch {
      try {
        const pagina = await listarEstudantes(1, 1);
        setMetricas({
          totalEstudantesAcompanhadosAtivos: 0,
          totalAtendimentosMesAtual: 0,
          totalAlunosEmRiscoDeEvasao: 0,
          totalEstudantesAtivos: pagina.total,
          totalAcompanhamentosAlta: 0,
          totalAcompanhamentosEvasao: 0,
          totalAtendimentosRealizados: 0,
          alertasRiscoEvasao: [],
        });
      } catch {
        setErro(true);
      }
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    void carregarDashboard();
  }, [carregarDashboard]);

  useEffect(() => {
    void carregarAlertas();
  }, [carregarAlertas]);

  return (
    <div className="space-y-8">
      {/* Cabeçalho do Painel Gerencial */}
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">
            Painel Gerencial e Indicadores — CLAI
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Visão consolidada do acompanhamento pedagógico, atendimentos realizados e
            monitoramento preventivo de permanência estudantil no IFPB Campus Cajazeiras.
          </p>
        </div>

        <button
          type="button"
          disabled={carregando || carregandoAlertas}
          onClick={() => {
            void carregarDashboard();
            void carregarAlertas();
          }}
          className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 shadow-2xs transition hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw
            className={`size-3.5 ${carregando ? 'animate-spin text-blue-600' : ''}`}
            aria-hidden="true"
          />
          Atualizar Indicadores
        </button>
      </div>

      {/* Cards Principais de Estatísticas */}
      <section aria-label="Indicadores principais da CLAI">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="flex size-10 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
                <Users className="size-5" aria-hidden="true" />
              </span>
              <span className="rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700">
                Fase 01
              </span>
            </div>
            <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Estudantes Ativos
            </p>
            <p className="mt-1 text-3xl font-bold text-slate-900">
              {carregando ? '…' : erro ? '—' : (metricas?.totalEstudantesAtivos ?? 0)}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Cadastrados na base institucional da CLAI
            </p>
          </div>

          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="flex size-10 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
                <Activity className="size-5" aria-hidden="true" />
              </span>
              <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                Em Andamento
              </span>
            </div>
            <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Acompanhados Ativos
            </p>
            <p className="mt-1 text-3xl font-bold text-slate-900">
              {carregando
                ? '…'
                : erro
                  ? '—'
                  : (metricas?.totalEstudantesAcompanhadosAtivos ?? 0)}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              {metricas?.totalAcompanhamentosAlta ?? 0} com alta/concluído ·{' '}
              {metricas?.totalAcompanhamentosEvasao ?? 0} em evasão/pausado
            </p>
          </div>

          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="flex size-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
                <CalendarCheck2 className="size-5" aria-hidden="true" />
              </span>
              <span className="rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-semibold text-indigo-700">
                Mês Atual
              </span>
            </div>
            <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Atendimentos no Mês
            </p>
            <p className="mt-1 text-3xl font-bold text-slate-900">
              {carregando
                ? '…'
                : erro
                  ? '—'
                  : (metricas?.totalAtendimentosMesAtual ?? 0)}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              {metricas?.totalAtendimentosRealizados ?? 0} atendimentos registrados no total
            </p>
          </div>

          <div className="rounded-xl border border-amber-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="flex size-10 items-center justify-center rounded-xl bg-amber-50 text-amber-600">
                <AlertTriangle className="size-5" aria-hidden="true" />
              </span>
              <span className="rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-800">
                Permanência
              </span>
            </div>
            <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Alertas de Risco
            </p>
            <p className="mt-1 text-3xl font-bold text-amber-700">
              {carregando
                ? '…'
                : erro
                  ? '—'
                  : (metricas?.totalAlunosEmRiscoDeEvasao ?? alertas.length)}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Estudantes sem atendimento recente ou pausados
            </p>
          </div>
        </div>
      </section>

      {/* Painel de Alertas de Risco de Evasão */}
      <section
        aria-labelledby="titulo-alertas-evasao"
        className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
      >
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-4">
          <div className="flex items-start gap-3">
            <span className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-amber-50 text-amber-600">
              <AlertTriangle className="size-5" aria-hidden="true" />
            </span>
            <div>
              <h3 id="titulo-alertas-evasao" className="text-lg font-bold text-slate-900">
                Alertas Preventivos de Risco de Evasão
              </h3>
              <p className="text-xs text-slate-600">
                Estudantes em acompanhamento ativo há 30 dias ou mais sem atendimento
                registrado ou com ciclo pausado.
              </p>
            </div>
          </div>
        </div>

        {carregandoAlertas ? (
          <div className="flex items-center justify-center gap-2 py-10 text-sm text-slate-600">
            <LoaderCircle className="size-5 animate-spin text-blue-600" aria-hidden="true" />
            <span>Verificando frequência de atendimentos e sinais de risco…</span>
          </div>
        ) : alertas.length > 0 ? (
          <div className="mt-4 overflow-hidden rounded-lg border border-slate-200">
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-bold uppercase tracking-wider text-slate-600">
                  <th className="px-4 py-3">Estudante</th>
                  <th className="px-4 py-3">Curso</th>
                  <th className="px-4 py-3">Último Atendimento</th>
                  <th className="px-4 py-3">Nível / Motivo do Alerta</th>
                  <th className="px-4 py-3 text-right">Ação</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {alertas.map((alerta) => {
                  const critico = alerta.nivelAtencao === 'CRITICO';
                  return (
                    <tr
                      key={alerta.matriculaAluno}
                      className="transition hover:bg-amber-50/40"
                    >
                      <td className="px-4 py-3">
                        <p className="font-bold text-slate-900">{alerta.nomeAluno}</p>
                        <p className="text-xs text-slate-500">
                          Matrícula: {alerta.matriculaAluno}
                        </p>
                      </td>
                      <td className="px-4 py-3 text-xs font-medium text-slate-700">
                        {alerta.curso}
                      </td>
                      <td className="px-4 py-3 text-xs text-slate-700">
                        {formatarDataCurta(alerta.dataUltimoAtendimento)}
                        {alerta.diasSemAtendimento >= 0 && (
                          <span
                            className={`ml-1.5 font-semibold ${
                              critico ? 'text-rose-700' : 'text-amber-700'
                            }`}
                          >
                            ({alerta.diasSemAtendimento}d)
                          </span>
                        )}
                      </td>
                      <td className="px-4 py-3">
                        <div className="flex flex-wrap items-center gap-1.5">
                          <span
                            className={`inline-flex rounded-full border px-2 py-0.5 text-[11px] font-bold uppercase ${
                              critico
                                ? 'border-rose-200 bg-rose-50 text-rose-700'
                                : 'border-amber-200 bg-amber-50 text-amber-800'
                            }`}
                          >
                            {critico ? 'Crítico' : 'Atenção'}
                          </span>
                          <span className="text-xs text-slate-700">
                            {alerta.motivoAlerta}
                          </span>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <Link
                          to={`/estudantes/${encodeURIComponent(alerta.matriculaAluno)}?aba=acompanhamento`}
                          className="inline-flex items-center gap-1.5 rounded-lg bg-blue-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-blue-700"
                        >
                          Registrar Atendimento
                          <ArrowRight className="size-3.5" aria-hidden="true" />
                        </Link>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
              </table>
            </div>

            <Paginacao
              paginaAtual={paginaAlertas}
              totalPaginas={totalPaginasAlertas}
              totalItens={totalAlertas}
              itensNaPagina={alertas.length}
              tamanhoPagina={tamanhoAlertas}
              rotuloSingular="alerta"
              rotuloPlural="alertas"
              ariaLabel="Paginação de alertas de evasão"
              onMudarPagina={setPaginaAlertas}
              onMudarTamanho={(novoTamanho) => {
                setTamanhoAlertas(novoTamanho);
                setPaginaAlertas(1);
              }}
            />
          </div>
        ) : (
          <div className="mt-4 rounded-xl border border-emerald-100 bg-emerald-50/50 px-5 py-6 text-center">
            <p className="text-sm font-bold text-emerald-900">
              Nenhum estudante em situação de atraso crítico de atendimento
            </p>
            <p className="mt-0.5 text-xs text-emerald-700">
              Todos os estudantes em acompanhamento ativo estão com atendimentos dentro do
              prazo regular de monitoramento.
            </p>
          </div>
        )}
      </section>

      {/* Ações Rápidas */}
      <section aria-labelledby="titulo-acoes-rapidas">
        <h3 id="titulo-acoes-rapidas" className="text-lg font-bold text-slate-900">
          Ações Rápidas da Coordenação
        </h3>
        <div className="mt-3 grid gap-4 sm:grid-cols-2">
          {acoesRapidas.map(({ to, titulo, descricao, icon: Icon }) => (
            <Link
              key={to}
              to={to}
              className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-blue-300 hover:shadow-md focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600"
            >
              <span className="flex size-12 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
                <Icon className="size-6" aria-hidden="true" />
              </span>
              <span className="flex-1">
                <span className="block font-bold text-slate-900">{titulo}</span>
                <span className="mt-0.5 block text-xs text-slate-600">{descricao}</span>
              </span>
              <ArrowRight className="size-5 text-slate-400" aria-hidden="true" />
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
