import { http } from '../../api/http';
import type { Pagina } from '../../types/estudante';

export interface UsuarioGestao {
  id: number;
  email: string;
  ativo: boolean;
  criadoEm?: string;
  roles: string[];
}

export interface NovoUsuarioRequest {
  email: string;
  senha: string;
  roles: string[];
}

interface PaginaApi<T> {
  content: T[];
  totalElements?: number;
  totalPages?: number;
  number?: number;
  size?: number;
  page?: { totalElements: number; totalPages: number; number: number; size: number };
}

export const usuarioService = {
  async listar(): Promise<UsuarioGestao[]> {
    const response = await http.get<UsuarioGestao[] | PaginaApi<UsuarioGestao>>('/usuarios', {
      params: { size: 200 },
    });
    return Array.isArray(response.data) ? response.data : (response.data?.content ?? []);
  },

  async listarPaginado(
    pagina = 1,
    tamanho = 10,
    busca?: string,
  ): Promise<Pagina<UsuarioGestao>> {
    const response = await http.get<UsuarioGestao[] | PaginaApi<UsuarioGestao>>('/usuarios', {
      params: {
        page: pagina - 1,
        size: tamanho,
        ...(busca ? { busca } : {}),
      },
    });
    const dados = response.data;
    if (Array.isArray(dados)) {
      return {
        itens: dados,
        total: dados.length,
        totalPaginas: 1,
        pagina: 1,
        tamanho: dados.length || tamanho,
      };
    }
    const meta = dados.page ?? dados;
    const itens = dados.content ?? [];
    return {
      itens,
      total: meta.totalElements ?? itens.length,
      totalPaginas: Math.max(1, meta.totalPages ?? 1),
      pagina: (meta.number ?? pagina - 1) + 1,
      tamanho: meta.size ?? tamanho,
    };
  },

  async criar(dados: NovoUsuarioRequest): Promise<UsuarioGestao> {
    const response = await http.post<UsuarioGestao>('/usuarios', dados);
    return response.data;
  },

  async alterarStatus(id: number, ativo: boolean, senha?: string): Promise<UsuarioGestao> {
    const response = await http.patch<UsuarioGestao>(`/usuarios/${id}/status`, {
      ativo,
      ...(senha !== undefined ? { senha } : {}),
    });
    return response.data;
  },
};
