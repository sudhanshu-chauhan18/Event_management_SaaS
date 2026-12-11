import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { errorMessage } from '../../api/client'
import { Alert, Button, Card, Label, TextInput } from '../../components/ui'
import AuthShell from '../../components/AuthShell'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const loggedIn = await login(email.trim(), password)
      navigate(loggedIn?.role === 'ADMIN' ? '/admin' : '/dashboard')
    } catch (err) {
      setError(errorMessage(err, 'Login failed'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthShell
      title="Welcome back"
      subtitle="Sign in to manage your events"
      footer={
        <>
          Don&apos;t have an account?{' '}
          <Link to="/signup" className="text-indigo-600 font-semibold hover:underline">
            Create one
          </Link>
        </>
      }
    >
      <Card className="p-6 sm:p-7">
        <form onSubmit={handleSubmit} className="space-y-4">
            <Alert type="error">{error}</Alert>

            <div>
              <Label htmlFor="email" required>Email</Label>
              <TextInput
                id="email"
                type="email"
                autoComplete="email"
                placeholder="you@org.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div>
              <Label htmlFor="password" required>Password</Label>
              <TextInput
                id="password"
                type="password"
                autoComplete="current-password"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>

          <Button type="submit" loading={loading} className="w-full" size="lg">
            Sign in
          </Button>
        </form>
      </Card>
    </AuthShell>
  )
}
