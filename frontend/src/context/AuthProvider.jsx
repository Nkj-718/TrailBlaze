
import { useCallback, useEffect, useState } from 'react'
import AuthContext from './AuthContext'
import api, {
  clearAuthTokens,
  refreshSession,
  setAuthTokens,
} from '../services/api'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  const loadCurrentUser = useCallback(async () => {
    const response = await api.get('/users/me')
    setUser(response.data)
    return response.data
  }, [])

  const login = useCallback(async (email, password) => {
    const response = await api.post('/auth/login', {
      email,
      password,
    })

    setAuthTokens(response.data)
    return loadCurrentUser()
  }, [loadCurrentUser])

    const register = useCallback(
      async (fullName, email, password, confirmPassword) => {
        const response = await api.post('/auth/register', {
          fullName,
          email: email.trim().toLowerCase(),
          password,
          confirmPassword,
        })
      
        return response.data
      },
      []
    )

  const logout = useCallback(async () => {
    const refreshToken = sessionStorage.getItem('refreshToken')

    try {
      await api.post('/auth/logout', { refreshToken })
    } finally {
      clearAuthTokens()
      setUser(null)
    }
  }, [])

  useEffect(() => {
    let active = true

    async function restoreSession() {
      try {
        await refreshSession()
        const response = await api.get('/users/me')

        if (active) {
          setUser(response.data)
        }
      } catch {
        clearAuthTokens()

        if (active) {
          setUser(null)
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    function handleSessionExpired() {
      setUser(null)
      setLoading(false)
    }

    window.addEventListener('auth:session-expired', handleSessionExpired)
    restoreSession()

    return () => {
      active = false
      window.removeEventListener('auth:session-expired', handleSessionExpired)
    }
  }, [])

  return (
    <AuthContext.Provider
      value={{
          user,
          isAuthenticated: Boolean(user),
          loading,
          login,
          register,
          logout,
        }}
    >
      {children}
    </AuthContext.Provider>
  )
}
