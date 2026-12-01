import { useCallback, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { AuthContext } from './authContext'
import { finalizarSessao, salvarTokens } from './authService'

export function AuthProvider({ children }: { children: ReactNode }) {
  // começa com o token salvo, assim o login sobrevive a um F5
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))

  const signIn = useCallback((tokens: { token: string; refreshToken: string }) => {
    salvarTokens(tokens)
    setToken(tokens.token)
  }, [])

  const signOut = useCallback(async () => {
    const refreshToken = localStorage.getItem('refreshToken')
    setToken(null)
    await finalizarSessao(refreshToken)
  }, [])

  const value = useMemo(
    () => ({ token, isAuthenticated: token !== null, signIn, signOut }),
    [token, signIn, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
