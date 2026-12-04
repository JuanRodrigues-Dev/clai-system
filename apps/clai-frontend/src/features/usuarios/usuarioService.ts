import { http } from '../../api/http';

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

export const usuarioService = {
  async listar(): Promise<UsuarioGestao[]> {
    const response = await http.get<UsuarioGestao[]>('/usuarios');
    return response.data;
  },

  async criar(dados: NovoUsuarioRequest): Promise<UsuarioGestao> {
    const response = await http.post<UsuarioGestao>('/usuarios', dados);
    return response.data;
  },

  async alterarStatus(id: number, ativo: boolean): Promise<UsuarioGestao> {
    const response = await http.patch<UsuarioGestao>(`/usuarios/${id}/status`, { ativo });
    return response.data;
  },
};
