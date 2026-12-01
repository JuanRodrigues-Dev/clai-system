import { http } from '../../api/http';
import type { RaiRequest, RaiResponse } from '../../types/documentos';

export const raiService = {
  async listarRaisPorPea(peaId: number): Promise<RaiResponse[]> {
    const response = await http.get<RaiResponse[]>(`/rais/pea/${peaId}`);
    return response.data ?? [];
  },

  async listarPorPea(peaId: number): Promise<RaiResponse[]> {
    return this.listarRaisPorPea(peaId);
  },

  async registrarRai(dados: RaiRequest): Promise<RaiResponse> {
    const response = await http.post<RaiResponse>('/rais', dados);
    return response.data;
  },

  async atualizarRai(id: number, dados: RaiRequest): Promise<RaiResponse> {
    const response = await http.put<RaiResponse>(`/rais/${id}`, dados);
    return response.data;
  },
};
