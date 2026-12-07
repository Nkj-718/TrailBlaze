
import axios from 'axios'

const baseURL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

let accessToken = null
let refreshPromise = null

export function setAuthTokens(tokens) {
  accessToken = tokens.accessToken

  if (tokens.refreshToken) {
    sessionStorage.setItem('refreshToken', tokens.refreshToken)
  }
}

export function clearAuthTokens() {
  accessToken = null
  sessionStorage.removeItem('refreshToken')
}

export function refreshSession() {
  if (!refreshPromise) {
    const refreshToken = sessionStorage.getItem('refreshToken')

    if (!refreshToken) {
      return Promise.reject(new Error('No refresh token available'))
    }

    refreshPromise = axios
      .post(
        `${baseURL}/auth/refresh`,
        { refreshToken },
        { timeout: 15000 }
      )
      .then(({ data }) => {
        setAuthTokens(data)
        return data
      })
      .finally(() => {
        refreshPromise = null
      })
  }

  return refreshPromise
}

api.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const url = originalRequest?.url || ''

      const isAuthRequest =
        url.includes('/auth/login') ||
        url.includes('/auth/register') ||
        url.includes('/auth/refresh') ||
        url.includes('/auth/logout') ||
        url.includes('/auth/verify-email') ||
        url.includes('/auth/resend-verification')

    if (
      error.response?.status !== 401 ||
      !originalRequest ||
      originalRequest._retry ||
      isAuthRequest
    ) {
      return Promise.reject(error)
    }

    if (!sessionStorage.getItem('refreshToken')) {
      clearAuthTokens()
      window.dispatchEvent(new Event('auth:session-expired'))
      return Promise.reject(error)
    }

    originalRequest._retry = true

    try {
      const tokens = await refreshSession()

      originalRequest.headers.Authorization =
        `Bearer ${tokens.accessToken}`

      return api(originalRequest)
    } catch (refreshError) {
      clearAuthTokens()
      window.dispatchEvent(new Event('auth:session-expired'))
      return Promise.reject(refreshError)
    }
  }
)

export default api
