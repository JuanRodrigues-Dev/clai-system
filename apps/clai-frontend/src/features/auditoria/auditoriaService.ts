import { http } from '../../api/http';
import type {
  AuditoriaLogItem,
  FiltrosAuditoria,
  PaginaAuditoria,
} from '../../types/auditoria';

interface SpringPageAuditoria {
  content?: AuditoriaLogItem[];
  totalElements?: number;
  totalPages?: number;
  number?: number;
  size?: number;
  page?: {
    totalElements?: number;
    totalPages?: number;
    number?: number;
    size?: number;
  };
}

export const auditoriaService = {
  async listarLogs(filtros: FiltrosAuditoria = {}): Promise<PaginaAuditoria> {
    const paginaZeroBased = Math.max(0, (filtros.page ?? 1) - 1);
    const tamanho = filtros.size ?? 15;

    const params: Record<string, string | number | boolean> = {
      page: paginaZeroBased,
      size: tamanho,
    };

    if (filtros.usuarioEmail?.trim()) {
      params.usuarioEmail = filtros.usuarioEmail.trim();
    }
    if (filtros.recurso?.trim()) {
      params.recurso = filtros.recurso.trim();
    }
    if (filtros.acao?.trim()) {
      params.acao = filtros.acao.trim();
    }
    if (filtros.identificadorRecurso?.trim()) {
      params.identificadorRecurso = filtros.identificadorRecurso.trim();
    }
    if (filtros.somenteAlteracoes) {
      params.somenteAlteracoes = true;
    }
    if (filtros.inicio?.trim()) {
      params.inicio = `${filtros.inicio.trim()}T00:00:00Z`;
    }
    if (filtros.fim?.trim()) {
      params.fim = `${filtros.fim.trim()}T23:59:59Z`;
    }

    const response = await http.get<SpringPageAuditoria | AuditoriaLogItem[]>(
      '/auditoria',
      { params },
    );

    if (Array.isArray(response.data)) {
      return {
        itens: response.data,
        total: response.data.length,
        totalPaginas: 1,
        pagina: 1,
        tamanho,
      };
    }

    const raw = response.data;
    const itens = raw.content ?? [];
    const total = raw.page?.totalElements ?? raw.totalElements ?? itens.length;
    const totalPaginas = Math.max(
      1,
      raw.page?.totalPages ?? raw.totalPages ?? Math.ceil(total / tamanho),
    );
    const numeroPagina = (raw.page?.number ?? raw.number ?? paginaZeroBased) + 1;

    return {
      itens,
      total,
      totalPaginas,
      pagina: numeroPagina,
      tamanho,
    };
  },
};
