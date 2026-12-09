import { createContext, useContext, useEffect, useState } from 'react'
import api, { tokenStore } from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [org, setOrg] = useState(null)
  const [loading, setLoading] = useState(true) // true while we restore a session

  // On first load, if a token exists, fetch the current profile.
  useEffect(() => {
    const token = tokenStore.get()
    if (!token) {
      setLoading(false)
      return
    }
    api
      .get('/api/auth/me')
      .then((res) => setOrg(res.data))
      .catch(() => {
        tokenStore.clear()
        setOrg(null)
      })
      .finally(() => setLoading(false))
  }, [])

  async function login(email, password) {
    const res = await api.post('/api/auth/login', { email, password })
    tokenStore.set(res.data.token)
    setOrg(res.data.organization)
    return res.data.organization
  }

  async function signup(formData) {
    // formData is a FormData instance (fields + optional logo file).
    const res = await api.post('/api/auth/signup', formData)
    tokenStore.set(res.data.token)
    setOrg(res.data.organization)
    return res.data.organization
  }

  function logout() {
    api.post('/api/auth/logout').catch(() => {})
    tokenStore.clear()
    setOrg(null)
  }

  // Lets other pages update the cached org (e.g. after a profile edit).
  function updateOrg(next) {
    setOrg(next)
  }

  const value = { org, loading, login, signup, logout, updateOrg, isAuthenticated: !!org }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider')
  return ctx
}
