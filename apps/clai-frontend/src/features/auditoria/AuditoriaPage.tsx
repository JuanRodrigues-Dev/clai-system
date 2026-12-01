import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  AlertCircle,
  Calendar,
  Clock,
  Filter,
  LoaderCircle,
  Lock,
  RotateCcw,
  Search,
  ShieldCheck,
  UserCheck,
} from 'lucide-react';
import { auditoriaService } from './auditoriaService';
import type { AuditoriaLogItem, PaginaAuditoria } from '../../types/auditoria';
import { extractErrorMessage } from '../../shared/errorHelper';

const RECURSOS_DISPONIVEIS = [
  'ESTUDANTE',
  'ESTUDO_CASO',
  'ACOMPANHAMENTO',
  'ATENDIMENTO',
  'PLANO_ACAO',
  'PEI',
  'PEA_DISCIPLINA',
  'RAI',
  'CURSO',
  'DISCIPLINA',
  'USUARIO',
];

const ACOES_DISPONIVEIS = ['LEITURA', 'CRIACAO', 'ATUALIZACAO', 'INATIVACAO'];

const ACAO_BADGES: Record<string, string> = {
  LEITURA: 'bg-sky-50 text-sky-700 border-sky-200',
  CRIACAO: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  ATUALIZACAO: 'bg-amber-50 text-amber-700 border-amber-200',
  INATIVACAO: 'bg-red-50 text-red-700 border-red-200',
};

const ACAO_LABELS: Record<string, string> = {
  LEITURA: 'Leitura',
  CRIACAO: 'Criação',
  ATUALIZACAO: 'Atualização',
  INATIVACAO: 'Inativação',
};

const RECURSO_LABELS: Record<string, string> = {
  ESTUDANTE: 'Estudante',
  ESTUDO_CASO: 'Estudo de Caso',
  ACOMPANHAMENTO: 'Acompanhamento',
  ATENDIMENTO: 'Atendimento',
  PLANO_ACAO: 'Plano de Ação',
  PEI: 'PEI',
  PEA_DISCIPLINA: 'PEA por Disciplina',
  RAI: 'Relatório RAI',
  CURSO: 'Curso',
  DISCIPLINA: 'Disciplina',
  USUARIO: 'Usuário / Acesso',
};

function formatarTimestamp(iso?: string): string {
  if (!iso) return '—';
  const data = new Date(iso);
  if (Number.isNaN(data.getTime())) return iso;
  return data.toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });
}

export default function AuditoriaPage() {
  const [paginaDados, setPaginaDados] = useState<PaginaAuditoria | null>(null);
  const [paginaAtual, setPaginaAtual] = useState(1);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  const [usuarioEmailInput, setUsuarioEmailInput] = useState('');
  const [recursoInput, setRecursoInput] = useState('');
  const [acaoInput, setAcaoInput] = useState('');
  const [somenteAlteracoes, setSomenteAlteracoes] = useState(true);
  const [inicioInput, setInicioInput] = useState('');
  const [fimInput, setFimInput] = useState('');

  const [filtrosAplicados, setFiltrosAplicados] = useState({
    usuarioEmail: '',
    recurso: '',
    acao: '',
    inicio: '',
    fim: '',
  });

  const carregarAuditoria = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await auditoriaService.listarLogs({
        ...filtrosAplicados,
        somenteAlteracoes: filtrosAplicados.acao ? false : somenteAlteracoes,
        page: paginaAtual,
        size: 15,
      });
      setPaginaDados(resultado);
    } catch (err) {
      setErro(
        extractErrorMessage(
          err,
          'Não foi possível carregar o Histórico de Auditoria. Esta visualização é restrita aos Administradores do Sistema.',
        ),
      );
    } finally {
      setCarregando(false);
    }
  }, [paginaAtual, filtrosAplicados, somenteAlteracoes]);

  useEffect(() => {
    void carregarAuditoria();
  }, [carregarAuditoria]);

  function handleFiltrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setPaginaAtual(1);
    setFiltrosAplicados({
      usuarioEmail: usuarioEmailInput.trim(),
      recurso: recursoInput,
      acao: acaoInput,
      inicio: inicioInput,
      fim: fimInput,
    });
  }

  function handleLimpar() {
    setUsuarioEmailInput('');
    setRecursoInput('');
    setAcaoInput('');
    setSomenteAlteracoes(true);
    setInicioInput('');
    setFimInput('');
    setPaginaAtual(1);
    setFiltrosAplicados({
      usuarioEmail: '',
      recurso: '',
      acao: '',
      inicio: '',
      fim: '',
    });
  }

  const logs: AuditoriaLogItem[] = paginaDados?.itens ?? [];

  return (
    <div className="space-y-6">
      {/* Cabeçalho Institucional de Auditoria e Conformidade LGPD */}
      <section
        aria-labelledby="titulo-trilha-auditoria"
        className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
      >
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="flex items-start gap-3.5">
            <div className="flex size-12 shrink-0 items-center justify-center rounded-xl bg-slate-900 text-white">
              <ShieldCheck className="size-6 text-emerald-400" aria-hidden="true" />
            </div>
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h2 id="titulo-trilha-auditoria" className="text-lg font-bold text-slate-900">
                  Histórico de Auditoria e Rastreabilidade
                </h2>
                <span className="inline-flex items-center gap-1 rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                  <Lock className="size-3" aria-hidden="true" />
                  Registro Protegido (LGPD)
                </span>
              </div>
              <p className="mt-1 max-w-3xl text-sm text-slate-600">
                Acompanhamento cronológico de criações, atualizações, inativações e acessos em
                prontuários e documentos pedagógicos da CLAI, com acesso restrito aos{' '}
                <strong className="font-semibold text-slate-800">
                  Administradores do Sistema
                </strong>
                .
              </p>
            </div>
          </div>

          {paginaDados && (
            <div className="rounded-lg border border-slate-200 bg-slate-50 px-4 py-2.5 text-right">
              <span className="block text-xs font-semibold uppercase tracking-wide text-slate-500">
                Eventos Auditados
              </span>
              <span className="text-xl font-bold text-slate-900">{paginaDados.total}</span>
            </div>
          )}
        </div>

        {/* Filtros de Pesquisa de Auditoria */}
        <form
          onSubmit={handleFiltrar}
          aria-label="Filtrar eventos da trilha de auditoria"
          className="mt-5 grid gap-3 border-t border-slate-100 pt-5 sm:grid-cols-2 lg:grid-cols-6"
        >
          <div className="lg:col-span-2">
            <label
              htmlFor="auditoria-usuario"
              className="block text-xs font-semibold text-slate-700"
            >
              E-mail do Usuário
            </label>
            <div className="relative mt-1">
              <Search
                className="pointer-events-none absolute top-1/2 left-3 size-3.5 -translate-y-1/2 text-slate-400"
                aria-hidden="true"
              />
              <input
                id="auditoria-usuario"
                type="text"
                placeholder="Ex.: admin@gmail.com"
                value={usuarioEmailInput}
                onChange={(e) => setUsuarioEmailInput(e.target.value)}
                className="w-full rounded-lg border border-slate-300 bg-white py-2 pr-3 pl-8 text-xs text-slate-900 shadow-2xs focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor="auditoria-recurso"
              className="block text-xs font-semibold text-slate-700"
            >
              Módulo / Recurso
            </label>
            <select
              id="auditoria-recurso"
              value={recursoInput}
              onChange={(e) => setRecursoInput(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 shadow-2xs focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
            >
              <option value="">Todos os recursos</option>
              {RECURSOS_DISPONIVEIS.map((rec) => (
                <option key={rec} value={rec}>
                  {RECURSO_LABELS[rec] ?? rec}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="auditoria-acao"
              className="block text-xs font-semibold text-slate-700"
            >
              Tipo de Operação
            </label>
            <select
              id="auditoria-acao"
              value={acaoInput}
              onChange={(e) => setAcaoInput(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 shadow-2xs focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
            >
              <option value="">Todas as ações</option>
              {ACOES_DISPONIVEIS.map((ac) => (
                <option key={ac} value={ac}>
                  {ACAO_LABELS[ac] ?? ac}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="auditoria-inicio"
              className="block text-xs font-semibold text-slate-700"
            >
              Data Inicial
            </label>
            <input
              id="auditoria-inicio"
              type="date"
              value={inicioInput}
              onChange={(e) => setInicioInput(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 shadow-2xs focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
            />
          </div>

          <div>
            <label htmlFor="auditoria-fim" className="block text-xs font-semibold text-slate-700">
              Data Final
            </label>
            <input
              id="auditoria-fim"
              type="date"
              value={fimInput}
              onChange={(e) => setFimInput(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 shadow-2xs focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
            />
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 sm:col-span-2 lg:col-span-6">
            <div
              role="group"
              aria-label="Modo de exibição de operações"
              className="inline-flex rounded-lg border border-slate-200 bg-slate-50 p-1 text-xs font-semibold"
            >
              <button
                type="button"
                onClick={() => {
                  setSomenteAlteracoes(true);
                  setAcaoInput('');
                  setFiltrosAplicados((prev) => ({ ...prev, acao: '' }));
                  setPaginaAtual(1);
                }}
                className={`rounded-md px-3 py-1.5 transition ${
                  somenteAlteracoes && !filtrosAplicados.acao
                    ? 'bg-blue-600 text-white shadow-2xs'
                    : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                Apenas alterações (Criação / Edição)
              </button>
              <button
                type="button"
                onClick={() => {
                  setSomenteAlteracoes(false);
                  setAcaoInput('');
                  setFiltrosAplicados((prev) => ({ ...prev, acao: '' }));
                  setPaginaAtual(1);
                }}
                className={`rounded-md px-3 py-1.5 transition ${
                  !somenteAlteracoes && !filtrosAplicados.acao
                    ? 'bg-slate-800 text-white shadow-2xs'
                    : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                Incluir leituras (LGPD completo)
              </button>
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={handleLimpar}
                className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
              >
                <RotateCcw className="size-3.5" aria-hidden="true" />
                Limpar Filtros
              </button>

              <button
                type="submit"
                className="inline-flex items-center gap-1.5 rounded-lg bg-blue-600 px-4 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-blue-700 focus:ring-2 focus:ring-blue-600 focus:outline-none"
              >
                <Filter className="size-3.5" aria-hidden="true" />
                Aplicar Filtros
              </button>
            </div>
          </div>
        </form>
      </section>

      {/* Estado de Carregamento */}
      {carregando && (
        <div
          role="status"
          className="flex flex-col items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm"
        >
          <LoaderCircle className="size-8 animate-spin text-blue-600" aria-hidden="true" />
          <p className="font-semibold text-slate-800">
            Consultando registros imutáveis da trilha de auditoria…
          </p>
        </div>
      )}

      {/* Estado de Erro */}
      {!carregando && erro && (
        <div
          role="alert"
          className="flex items-center justify-between gap-4 rounded-xl border border-red-200 bg-red-50 px-5 py-4 text-sm text-red-700"
        >
          <div className="flex items-center gap-2.5">
            <AlertCircle className="size-5 shrink-0 text-red-600" aria-hidden="true" />
            <span>{erro}</span>
          </div>
          <button
            type="button"
            onClick={() => void carregarAuditoria()}
            className="rounded-lg border border-red-300 bg-white px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-100"
          >
            Tentar novamente
          </button>
        </div>
      )}

      {/* Tabela de Eventos Auditados */}
      {!carregando && !erro && logs.length > 0 && (
        <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50/80 text-xs font-bold uppercase tracking-wider text-slate-600">
                  <th className="px-4 py-3.5">Data / Hora</th>
                  <th className="px-4 py-3.5">Usuário Responsável</th>
                  <th className="px-4 py-3.5">Operação</th>
                  <th className="px-4 py-3.5">Módulo / Documento</th>
                  <th className="px-4 py-3.5">Identificador / Matrícula</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {logs.map((item) => {
                  const badgeClass =
                    ACAO_BADGES[item.acao] ?? 'bg-slate-100 text-slate-700 border-slate-200';
                  return (
                    <tr key={item.id} className="transition hover:bg-slate-50/80">
                      <td className="whitespace-nowrap px-4 py-3.5 text-xs font-medium text-slate-700">
                        <span className="inline-flex items-center gap-1.5">
                          <Clock className="size-3.5 text-slate-400" aria-hidden="true" />
                          {formatarTimestamp(item.timestamp)}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 text-xs font-semibold text-slate-900">
                        <span className="inline-flex items-center gap-1.5">
                          <UserCheck className="size-3.5 text-blue-600" aria-hidden="true" />
                          {item.usuarioEmail}
                        </span>
                      </td>
                      <td className="whitespace-nowrap px-4 py-3.5">
                        <span
                          className={`inline-flex rounded-full border px-2.5 py-0.5 text-[11px] font-bold ${badgeClass}`}
                        >
                          {ACAO_LABELS[item.acao] ?? item.acao}
                        </span>
                      </td>
                      <td className="whitespace-nowrap px-4 py-3.5 text-xs font-bold text-slate-800">
                        {RECURSO_LABELS[item.recurso] ?? item.recurso}
                      </td>
                      <td className="whitespace-nowrap px-4 py-3.5 font-mono text-xs text-slate-600">
                        {item.identificadorRecurso || '—'}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>

          {/* Paginação */}
          {paginaDados && paginaDados.totalPaginas > 1 && (
            <div className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-200 bg-slate-50/50 px-5 py-3">
              <p className="text-xs text-slate-600">
                Página <span className="font-bold text-slate-900">{paginaDados.pagina}</span> de{' '}
                <span className="font-bold text-slate-900">{paginaDados.totalPaginas}</span> (
                {paginaDados.total} registros)
              </p>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  disabled={paginaAtual <= 1}
                  onClick={() => setPaginaAtual((p) => Math.max(1, p - 1))}
                  className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-50"
                >
                  Anterior
                </button>
                <button
                  type="button"
                  disabled={paginaAtual >= paginaDados.totalPaginas}
                  onClick={() =>
                    setPaginaAtual((p) => Math.min(paginaDados.totalPaginas, p + 1))
                  }
                  className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-50"
                >
                  Próxima
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Estado Vazio */}
      {!carregando && !erro && logs.length === 0 && (
        <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white px-6 py-14 text-center">
          <Calendar className="size-10 text-slate-400" aria-hidden="true" />
          <h3 className="mt-3 text-base font-bold text-slate-900">
            Nenhum evento de auditoria encontrado
          </h3>
          <p className="mt-1 max-w-md text-sm text-slate-600">
            Realize consultas ou cadastros nos prontuários, estudos de caso ou PEIs para visualizar
            os eventos capturados automaticamente pela trilha de auditoria.
          </p>
        </div>
      )}
    </div>
  );
}
