import { http } from '../../api/http';
import type { Pagina } from '../../types/estudante';

interface PaginaApi<T> {
  content: T[];
  totalElements?: number;
  totalPages?: number;
  number?: number;
  size?: number;
  page?: { totalElements: number; totalPages: number; number: number; size: number };
}

export interface AlertaEvasaoItem {
  matriculaAluno: string;
  nomeAluno: string;
  curso: string;
  frequenciaMonitoramento?: string | null;
  statusAcompanhamento: string;
  dataUltimoAtendimento: string | null;
  diasSemAtendimento: number;
  nivelAtencao: 'CRITICO' | 'ATENCAO' | string;
  motivoAlerta: string;
}

export interface DashboardMetricas {
  totalEstudantesAcompanhadosAtivos: number;
  totalAtendimentosMesAtual: number;
  totalAlunosEmRiscoDeEvasao: number;
  totalEstudantesAtivos: number;
  totalAcompanhamentosAlta: number;
  totalAcompanhamentosEvasao: number;
  totalAtendimentosRealizados: number;
  alertasRiscoEvasao: AlertaEvasaoItem[];
}

interface RawAlertaEvasao {
  matriculaAluno?: string;
  matricula?: string;
  nomeAluno?: string;
  curso?: string;
  frequenciaMonitoramento?: string | null;
  statusAcompanhamento?: string;
  dataUltimoAtendimento?: string | null;
  ultimoAtendimento?: string | null;
  diasSemAtendimento?: number;
  nivelAtencao?: string;
  motivoAlerta?: string;
}

interface RawDashboardMetricas {
  totalEstudantesAcompanhadosAtivos?: number;
  totalAcompanhamentosAtivos?: number;
  totalAtendimentosMesAtual?: number;
  atendimentosMesAtual?: number;
  totalAlunosEmRiscoDeEvasao?: number;
  totalEstudantesAtivos?: number;
  totalAcompanhamentosAlta?: number;
  totalAcompanhamentosEvasao?: number;
  totalAtendimentosRealizados?: number;
  alertasRiscoEvasao?: RawAlertaEvasao[];
  alertasEvasao?: RawAlertaEvasao[];
}

function normalizarAlerta(raw: RawAlertaEvasao): AlertaEvasaoItem {
  const dias = Number(raw.diasSemAtendimento ?? 0);
  return {
    matriculaAluno: raw.matriculaAluno ?? raw.matricula ?? '',
    nomeAluno: raw.nomeAluno ?? 'Estudante',
    curso: raw.curso ?? 'Não informado',
    frequenciaMonitoramento: raw.frequenciaMonitoramento ?? null,
    statusAcompanhamento: raw.statusAcompanhamento ?? 'EM_ANDAMENTO',
    dataUltimoAtendimento: raw.dataUltimoAtendimento ?? raw.ultimoAtendimento ?? null,
    diasSemAtendimento: dias,
    nivelAtencao: raw.nivelAtencao ?? (dias >= 45 ? 'CRITICO' : 'ATENCAO'),
    motivoAlerta:
      raw.motivoAlerta ??
      `Estudante há ${dias} dias sem registro de atendimento na CLAI.`,
  };
}

function normalizarMetricas(raw: RawDashboardMetricas): DashboardMetricas {
  const alertasRaw = Array.isArray(raw.alertasRiscoEvasao)
    ? raw.alertasRiscoEvasao
    : Array.isArray(raw.alertasEvasao)
      ? raw.alertasEvasao
      : [];
  const alertas = alertasRaw.map(normalizarAlerta);

  return {
    totalEstudantesAcompanhadosAtivos: Number(
      raw.totalEstudantesAcompanhadosAtivos ?? raw.totalAcompanhamentosAtivos ?? 0,
    ),
    totalAtendimentosMesAtual: Number(
      raw.totalAtendimentosMesAtual ?? raw.atendimentosMesAtual ?? 0,
    ),
    totalAlunosEmRiscoDeEvasao: Number(
      raw.totalAlunosEmRiscoDeEvasao ?? alertas.length,
    ),
    totalEstudantesAtivos: Number(raw.totalEstudantesAtivos ?? 0),
    totalAcompanhamentosAlta: Number(raw.totalAcompanhamentosAlta ?? 0),
    totalAcompanhamentosEvasao: Number(raw.totalAcompanhamentosEvasao ?? 0),
    totalAtendimentosRealizados: Number(raw.totalAtendimentosRealizados ?? 0),
    alertasRiscoEvasao: alertas,
  };
}

export const dashboardService = {
  async obterMetricas(): Promise<DashboardMetricas> {
    const response = await http.get<RawDashboardMetricas>('/dashboard/metricas');
    return normalizarMetricas(response.data ?? {});
  },

  async listarAlertasPaginado(pagina = 1, tamanho = 10): Promise<Pagina<AlertaEvasaoItem>> {
    const response = await http.get<RawAlertaEvasao[] | PaginaApi<RawAlertaEvasao>>(
      '/dashboard/alertas',
      {
        params: {
          page: pagina - 1,
          size: tamanho,
        },
      },
    );
    const dados = response.data;
    if (Array.isArray(dados)) {
      const itens = dados.map(normalizarAlerta);
      return {
        itens,
        total: itens.length,
        totalPaginas: 1,
        pagina: 1,
        tamanho: itens.length || tamanho,
      };
    }
    const meta = dados.page ?? dados;
    const itens = (dados.content ?? []).map(normalizarAlerta);
    return {
      itens,
      total: meta.totalElements ?? itens.length,
      totalPaginas: Math.max(1, meta.totalPages ?? 1),
      pagina: (meta.number ?? pagina - 1) + 1,
      tamanho: meta.size ?? tamanho,
    };
  },
};
