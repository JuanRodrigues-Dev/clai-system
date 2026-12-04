export interface AuditoriaLogItem {
  id: number;
  timestamp: string;
  usuarioEmail: string;
  acao: string;
  recurso: string;
  identificadorRecurso?: string | null;
  ipOrigem?: string | null;
  detalhes?: string | null;
}

export interface FiltrosAuditoria {
  usuarioEmail?: string;
  recurso?: string;
  acao?: string;
  identificadorRecurso?: string;
  somenteAlteracoes?: boolean;
  inicio?: string;
  fim?: string;
  page?: number;
  size?: number;
}

export interface PaginaAuditoria {
  itens: AuditoriaLogItem[];
  total: number;
  totalPaginas: number;
  pagina: number;
  tamanho: number;
}
