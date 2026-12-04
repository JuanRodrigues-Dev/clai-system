import { createContext } from 'react'
import type { AuthTokens } from '../../types/auth'

export interface AuthContextValue {
  token: string | null
  isAuthenticated: boolean
  signIn: (tokens: AuthTokens) => void
  signOut: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)
