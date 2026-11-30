import { useCallback, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { AuthContext } from './authContext'
import { encerrarSessaoServidor } from './authService'

export function AuthProvider({ children }: { children: ReactNode }) {
  // começa com o token salvo, assim o login sobrevive a um F5
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))

  const signIn = useCallback((tokens: { token: string; refreshToken: string }) => {
    localStorage.setItem('token', tokens.token)
    localStorage.setItem('refreshToken', tokens.refreshToken)
    setToken(tokens.token)
  }, [])

  const signOut = useCallback(async () => {
    const refreshToken = localStorage.getItem('refreshToken')
    try {
      if (refreshToken && import.meta.env.VITE_USE_MOCK !== 'true') {
        await encerrarSessaoServidor(refreshToken)
      }
    } catch {
      // O logout local deve ser concluído mesmo se o servidor estiver indisponível.
    } finally {
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      setToken(null)
    }
  }, [])

  const value = useMemo(
    () => ({ token, isAuthenticated: token !== null, signIn, signOut }),
    [token, signIn, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
