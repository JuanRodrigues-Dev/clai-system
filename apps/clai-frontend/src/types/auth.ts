export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  refreshToken: string
}

export type AuthTokens = LoginResponse

export interface PerfilUsuario {
  id?: number | string
  email: string
  ativo: boolean
  criadoEm?: string
  roles: string[]
}
