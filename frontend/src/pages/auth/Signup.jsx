import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { errorMessage } from '../../api/client'
import { Alert, Button, Card, Label, TextInput, Textarea } from '../../components/ui'

export default function Signup() {
  const { signup } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    description: '',
  })
  const [logo, setLogo] = useState(null)
  const [logoPreview, setLogoPreview] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function update(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }))
  }

  function handleLogo(e) {
    const file = e.target.files?.[0]
    setLogo(file || null)
    setLogoPreview(file ? URL.createObjectURL(file) : null)
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const data = new FormData()
      data.append('name', form.name.trim())
      data.append('email', form.email.trim())
      data.append('phone', form.phone.trim())
      data.append('password', form.password)
      if (form.description.trim()) data.append('description', form.description.trim())
      if (logo) data.append('logo', logo)

      await signup(data)
      navigate('/dashboard')
    } catch (err) {
      setError(errorMessage(err, 'Sign up failed'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-full flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-lg">
        <div className="text-center mb-6">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-indigo-600 text-white text-xl font-bold mb-3">
            E
          </div>
          <h1 className="text-2xl font-bold text-slate-900">Create your organization</h1>
          <p className="text-slate-500 mt-1">Start publishing events in minutes</p>
        </div>

        <Card className="p-6">
          <form onSubmit={handleSubmit} className="space-y-4">
            <Alert type="error">{error}</Alert>

            <div>
              <Label htmlFor="name" required>Organization name</Label>
              <TextInput id="name" value={form.name} onChange={update('name')} placeholder="Tech Club" required />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <Label htmlFor="email" required>Email</Label>
                <TextInput id="email" type="email" value={form.email} onChange={update('email')} placeholder="you@org.com" required />
              </div>
              <div>
                <Label htmlFor="phone" required>Phone</Label>
                <TextInput id="phone" value={form.phone} onChange={update('phone')} placeholder="+91 98765 43210" required />
              </div>
            </div>

            <div>
              <Label htmlFor="password" required>Password</Label>
              <TextInput id="password" type="password" value={form.password} onChange={update('password')} placeholder="At least 6 characters" required />
            </div>

            <div>
              <Label htmlFor="description">Description</Label>
              <Textarea id="description" value={form.description} onChange={update('description')} placeholder="What does your organization do?" />
            </div>

            <div>
              <Label htmlFor="logo">Logo</Label>
              <div className="flex items-center gap-4">
                {logoPreview && (
                  <img src={logoPreview} alt="logo preview" className="w-14 h-14 rounded-lg object-cover border border-slate-200" />
                )}
                <input
                  id="logo"
                  type="file"
                  accept="image/*"
                  onChange={handleLogo}
                  className="block w-full text-sm text-slate-500 file:mr-3 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100"
                />
              </div>
            </div>

            <Button type="submit" loading={loading} className="w-full" size="lg">
              Create account
            </Button>
          </form>
        </Card>

        <p className="text-center text-sm text-slate-500 mt-6">
          Already have an account?{' '}
          <Link to="/login" className="text-indigo-600 font-medium hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  )
}
