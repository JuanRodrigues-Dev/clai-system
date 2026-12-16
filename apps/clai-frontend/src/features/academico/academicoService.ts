import axios from 'axios'
import { http } from '../../api/http'
import type { Curso, CursoPayload, Disciplina, DisciplinaPayload } from '../../types/academico'
import type { Pagina } from '../../types/estudante'

export class CursoDuplicadoError extends Error {}
export class DisciplinaDuplicadaError extends Error {}

interface PaginaApi<T> {
  content: T[]
  totalElements?: number
  totalPages?: number
  number?: number
  size?: number
  page?: { totalElements: number; totalPages: number; number: number; size: number }
}

export interface FiltrosCurso {
  busca?: string
  ativo?: boolean
}

export interface FiltrosDisciplina {
  busca?: string
  cursoId?: number | string
  ativo?: boolean
}

function normalizarPagina<T>(dados: T[] | PaginaApi<T>, pagina: number, tamanho: number): Pagina<T> {
  if (Array.isArray(dados)) {
    return {
      itens: dados,
      total: dados.length,
      totalPaginas: 1,
      pagina: 1,
      tamanho: dados.length || tamanho,
    }
  }
  const meta = dados.page ?? dados
  return {
    itens: dados.content ?? [],
    total: meta.totalElements ?? dados.content.length,
    totalPaginas: Math.max(1, meta.totalPages ?? 1),
    pagina: (meta.number ?? pagina - 1) + 1,
    tamanho: meta.size ?? tamanho,
  }
}

export async function listarCursos(apenasAtivos = false): Promise<Curso[]> {
  const response = await http.get<Curso[] | PaginaApi<Curso>>('/cursos', {
    params: {
      size: 200,
      ...(apenasAtivos ? { ativo: true } : {}),
    },
  })
  const lista = Array.isArray(response.data) ? response.data : (response.data?.content ?? [])
  return apenasAtivos ? lista.filter((c) => c.ativo !== false) : lista
}

export async function listarCursosPaginado(
  pagina = 1,
  tamanho = 10,
  filtros?: FiltrosCurso,
): Promise<Pagina<Curso>> {
  const response = await http.get<Curso[] | PaginaApi<Curso>>('/cursos', {
    params: {
      page: pagina - 1,
      size: tamanho,
      ...(filtros?.busca ? { busca: filtros.busca } : {}),
      ...(filtros?.ativo !== undefined ? { ativo: filtros.ativo } : {}),
    },
  })
  return normalizarPagina(response.data, pagina, tamanho)
}

export async function criarCurso(payload: CursoPayload): Promise<Curso> {
  try {
    const response = await http.post<Curso>('/cursos', payload)
    return response.data
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status === 409) {
      throw new CursoDuplicadoError()
    }
    throw error
  }
}

export async function atualizarCurso(id: number | string, payload: CursoPayload): Promise<Curso> {
  try {
    const response = await http.put<Curso>(`/cursos/${encodeURIComponent(String(id))}`, payload)
    return response.data
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status === 409) {
      throw new CursoDuplicadoError()
    }
    throw error
  }
}

export async function alterarStatusCurso(
  id: number | string,
  ativo: boolean,
  senha?: string,
): Promise<void> {
  await http.patch(`/cursos/${encodeURIComponent(String(id))}`, {
    ativo,
    ...(senha !== undefined ? { senha } : {}),
  })
}

export async function listarDisciplinas(cursoId?: number | string): Promise<Disciplina[]> {
  const response = await http.get<Disciplina[] | PaginaApi<Disciplina>>('/disciplinas', {
    params: {
      size: 200,
      ...(cursoId ? { cursoId } : {}),
    },
  })
  return Array.isArray(response.data) ? response.data : (response.data?.content ?? [])
}

export async function listarDisciplinasPaginado(
  pagina = 1,
  tamanho = 10,
  filtros?: FiltrosDisciplina,
): Promise<Pagina<Disciplina>> {
  const response = await http.get<Disciplina[] | PaginaApi<Disciplina>>('/disciplinas', {
    params: {
      page: pagina - 1,
      size: tamanho,
      ...(filtros?.busca ? { busca: filtros.busca } : {}),
      ...(filtros?.cursoId ? { cursoId: filtros.cursoId } : {}),
      ...(filtros?.ativo !== undefined ? { ativo: filtros.ativo } : {}),
    },
  })
  return normalizarPagina(response.data, pagina, tamanho)
}

export async function criarDisciplina(payload: DisciplinaPayload): Promise<Disciplina> {
  try {
    const response = await http.post<Disciplina>('/disciplinas', payload)
    return response.data
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status === 409) {
      throw new DisciplinaDuplicadaError()
    }
    throw error
  }
}

export async function atualizarDisciplina(
  id: number | string,
  payload: DisciplinaPayload,
): Promise<Disciplina> {
  try {
    const response = await http.put<Disciplina>(`/disciplinas/${encodeURIComponent(String(id))}`, payload)
    return response.data
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status === 409) {
      throw new DisciplinaDuplicadaError()
    }
    throw error
  }
}

export async function alterarStatusDisciplina(
  id: number | string,
  ativo: boolean,
  senha?: string,
): Promise<void> {
  await http.patch(`/disciplinas/${encodeURIComponent(String(id))}`, {
    ativo,
    ...(senha !== undefined ? { senha } : {}),
  })
}
