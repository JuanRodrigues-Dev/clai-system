import { useCallback, useEffect, useState } from 'react';
import {
  AlertCircle,
  Clock,
  LoaderCircle,
  Lock,
  RefreshCw,
  ShieldCheck,
  UserCheck,
} from 'lucide-react';
import { auditoriaService } from './auditoriaService';
import type { AuditoriaLogItem, PaginaAuditoria } from '../../types/auditoria';
import { extractErrorMessage } from '../../shared/errorHelper';

interface AuditoriaProntuarioTabProps {
  matricula: string;
  nomeEstudante: string;
}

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

export function AuditoriaProntuarioTab({
  matricula,
  nomeEstudante,
}: AuditoriaProntuarioTabProps) {
  const [paginaDados, setPaginaDados] = useState<PaginaAuditoria | null>(null);
  const [paginaAtual, setPaginaAtual] = useState(1);
  const [somenteAlteracoes, setSomenteAlteracoes] = useState(true);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  const carregarLogsProntuario = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await auditoriaService.listarLogs({
        identificadorRecurso: matricula,
        somenteAlteracoes,
        page: paginaAtual,
        size: 10,
      });
      setPaginaDados(resultado);
    } catch (err) {
      setErro(
        extractErrorMessage(
          err,
          'A consulta ao Histórico de Auditoria deste prontuário é restrita aos Administradores do Sistema.',
        ),
      );
    } finally {
      setCarregando(false);
    }
  }, [matricula, somenteAlteracoes, paginaAtual]);

  useEffect(() => {
    void carregarLogsProntuario();
  }, [carregarLogsProntuario]);

  const logs: AuditoriaLogItem[] = paginaDados?.itens ?? [];

  return (
    <section
      aria-labelledby="titulo-auditoria-prontuario"
      className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-4">
        <div className="flex items-start gap-3">
          <span className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-slate-900 text-emerald-400">
            <ShieldCheck className="size-5" aria-hidden="true" />
          </span>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h3 id="titulo-auditoria-prontuario" className="text-base font-bold text-slate-900">
                Auditoria do Prontuário — {nomeEstudante}
              </h3>
              <span className="inline-flex items-center gap-1 rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-[11px] font-semibold text-emerald-700">
                <Lock className="size-3" aria-hidden="true" />
                LGPD
              </span>
            </div>
            <p className="mt-0.5 text-xs text-slate-600">
              Histórico imutável de alterações vinculadas à matrícula{' '}
              <strong className="font-semibold text-slate-800">{matricula}</strong> (criações,
              edições e inativações; leituras disponíveis sob demanda).
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div
            role="group"
            aria-label="Filtro de operações do prontuário"
            className="inline-flex rounded-lg border border-slate-200 bg-slate-50 p-1 text-xs font-semibold"
          >
            <button
              type="button"
              onClick={() => {
                setSomenteAlteracoes(true);
                setPaginaAtual(1);
              }}
              className={`rounded-md px-2.5 py-1 transition ${
                somenteAlteracoes
                  ? 'bg-blue-600 text-white shadow-2xs'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              Apenas alterações
            </button>
            <button
              type="button"
              onClick={() => {
                setSomenteAlteracoes(false);
                setPaginaAtual(1);
              }}
              className={`rounded-md px-2.5 py-1 transition ${
                !somenteAlteracoes
                  ? 'bg-slate-800 text-white shadow-2xs'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              Incluir leituras
            </button>
          </div>

          <button
            type="button"
            disabled={carregando}
            onClick={() => void carregarLogsProntuario()}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-50"
          >
            <RefreshCw
              className={`size-3.5 ${carregando ? 'animate-spin text-blue-600' : ''}`}
              aria-hidden="true"
            />
            Atualizar
          </button>
        </div>
      </div>

      {carregando ? (
        <div
          role="status"
          className="flex items-center justify-center gap-2 py-12 text-sm text-slate-600"
        >
          <LoaderCircle className="size-5 animate-spin text-blue-600" aria-hidden="true" />
          <span>Consultando histórico de auditoria deste estudante…</span>
        </div>
      ) : erro ? (
        <div
          role="alert"
          className="mt-4 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800"
        >
          <AlertCircle className="mt-0.5 size-5 shrink-0 text-red-600" aria-hidden="true" />
          <div>
            <p className="font-semibold">Não foi possível exibir a auditoria</p>
            <p className="mt-0.5 text-xs text-red-700">{erro}</p>
          </div>
        </div>
      ) : logs.length === 0 ? (
        <div className="mt-4 rounded-xl border border-slate-200 bg-slate-50/70 px-6 py-10 text-center">
          <p className="text-sm font-semibold text-slate-800">
            {somenteAlteracoes
              ? 'Nenhuma criação ou edição registrada para este prontuário.'
              : 'Nenhum evento de auditoria encontrado para esta matrícula.'}
          </p>
          <p className="mt-1 text-xs text-slate-600">
            Qualquer criação ou atualização no cadastro, Estudo de Caso, Acompanhamento,
            Atendimentos, Plano de Ação ou PEI/PEA aparecerá aqui automaticamente.
          </p>
        </div>
      ) : (
        <>
          <div className="mt-4 overflow-x-auto">
            <table className="w-full border-collapse text-left text-xs">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 font-bold uppercase tracking-wider text-slate-600">
                  <th className="px-4 py-3">Data / Hora</th>
                  <th className="px-4 py-3">Usuário Responsável</th>
                  <th className="px-4 py-3">Operação</th>
                  <th className="px-4 py-3">Módulo / Documento</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {logs.map((item) => (
                  <tr key={item.id} className="transition hover:bg-slate-50/80">
                    <td className="whitespace-nowrap px-4 py-3 font-medium text-slate-700">
                      <span className="inline-flex items-center gap-1.5">
                        <Clock className="size-3.5 text-slate-400" aria-hidden="true" />
                        {formatarTimestamp(item.timestamp)}
                      </span>
                    </td>
                    <td className="px-4 py-3 font-semibold text-slate-900">
                      <span className="inline-flex items-center gap-1.5">
                        <UserCheck className="size-3.5 text-blue-600" aria-hidden="true" />
                        {item.usuarioEmail}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <span
                        className={`inline-flex rounded-full border px-2.5 py-0.5 text-[11px] font-bold ${
                          ACAO_BADGES[item.acao] ??
                          'border-slate-200 bg-slate-100 text-slate-700'
                        }`}
                      >
                        {ACAO_LABELS[item.acao] ?? item.acao}
                      </span>
                    </td>
                    <td className="px-4 py-3 font-semibold text-slate-700">
                      {RECURSO_LABELS[item.recurso] ?? item.recurso}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {paginaDados && paginaDados.totalPaginas > 1 && (
            <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-4 text-xs text-slate-600">
              <span>
                Página <strong>{paginaDados.pagina}</strong> de{' '}
                <strong>{paginaDados.totalPaginas}</strong> ({paginaDados.total} eventos)
              </span>
              <div className="flex gap-2">
                <button
                  type="button"
                  disabled={paginaAtual <= 1}
                  onClick={() => setPaginaAtual((p) => Math.max(1, p - 1))}
                  className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-40"
                >
                  Anterior
                </button>
                <button
                  type="button"
                  disabled={paginaAtual >= paginaDados.totalPaginas}
                  onClick={() => setPaginaAtual((p) => p + 1)}
                  className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-40"
                >
                  Próxima
                </button>
              </div>
            </div>
          )}
        </>
      )}
    </section>
  );
}
