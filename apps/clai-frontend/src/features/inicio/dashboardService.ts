import { http } from '../../api/http';

export interface AlertaEvasaoItem {
  matricula: string;
  nomeAluno: string;
  curso: string;
  statusAcompanhamento: string;
  ultimoAtendimento: string | null;
  diasSemAtendimento: number;
  motivoAlerta: string;
}

export interface DashboardMetricas {
  totalEstudantesAtivos: number;
  totalAcompanhamentosAtivos: number;
  totalAcompanhamentosAlta: number;
  totalAcompanhamentosEvasao: number;
  totalPeisAtivos: number;
  totalPeisHomologados: number;
  atendimentosMesAtual: number;
  totalPlanosAcaoAtivos: number;
  alertasEvasao: AlertaEvasaoItem[];
}

export const dashboardService = {
  async obterMetricas(): Promise<DashboardMetricas> {
    const response = await http.get<DashboardMetricas>('/dashboard/metricas');
    return response.data;
  },
};
