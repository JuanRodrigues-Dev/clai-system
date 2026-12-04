import axios from 'axios';

export function isForbiddenError(err: unknown): boolean {
  return axios.isAxiosError(err) && err.response?.status === 403;
}

export function extractErrorMessage(err: unknown, fallbackMessage: string): string {
  if (axios.isAxiosError(err)) {
    const status = err.response?.status;
    const data = err.response?.data as
      | { detail?: string; message?: string; title?: string }
      | undefined;
    if (data?.detail) return data.detail;
    if (data?.message) return data.message;
    if (status === 403) {
      return 'Você não tem permissão para acessar esta funcionalidade com o seu perfil atual.';
    }
    if (data?.title) return data.title;
    return fallbackMessage;
  }
  if (err instanceof Error && err.message && !err.message.startsWith('Request failed')) {
    return err.message;
  }
  return fallbackMessage;
}
