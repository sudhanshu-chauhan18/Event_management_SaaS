import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts'
import { useAuth } from '../context/AuthContext'
import useDocumentTitle from '../hooks/useDocumentTitle'
import { dashboardApi } from '../api/dashboard'
import { eventsApi, formatDate, STATUS_COLORS } from '../api/events'
import { errorMessage } from '../api/client'
import { Alert, Badge, Button, Card, PageLoader } from '../components/ui'

/**
 * Organization dashboard (Module 2). Headline counters across every event, a
 * per-event registration bar chart, the next upcoming events, and a recent
 * registration feed — all from a single `/api/dashboard` call.
 */
export default function Dashboard() {
  const { org } = useAuth()
  useDocumentTitle('Dashboard')
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    dashboardApi
      .org()
      .then(setData)
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <PageLoader />
  if (error) return <Alert type="error">{error}</Alert>
  if (!data) return null

  const chartData = (data.registrationsByEvent || []).map((e) => ({
    name: e.eventName.length > 14 ? e.eventName.slice(0, 13) + '…' : e.eventName,
    registrations: e.count,
  }))

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Welcome, {org?.name} 👋</h1>
          <p className="text-slate-500 mt-1">Here&apos;s how your events are doing.</p>
        </div>
        <Link to="/events/new"><Button>+ Create event</Button></Link>
      </div>

      {/* Headline counters */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <Stat label="Total events" value={data.totalEvents} icon="🗓️" tint="bg-slate-100" />
        <Stat label="Published" value={data.publishedEvents} icon="🌐" tint="bg-emerald-50" accent="text-emerald-600" />
        <Stat label="Drafts" value={data.draftEvents} icon="✏️" tint="bg-amber-50" accent="text-amber-600" />
        <Stat label="Registrations" value={data.totalRegistrations} icon="🎟️" tint="bg-indigo-50" accent="text-indigo-600" />
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Registrations by event chart */}
        <Card className="p-6 lg:col-span-2">
          <h2 className="font-semibold text-slate-900 mb-4">Registrations by event</h2>
          {chartData.length === 0 ? (
            <Empty>No registrations yet. Publish an event and share its link.</Empty>
          ) : (
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={chartData} margin={{ top: 4, right: 8, left: -16, bottom: 4 }}>
                  <defs>
                    <linearGradient id="barBrand" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#6366f1" />
                      <stop offset="100%" stopColor="#7c3aed" />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#eef2f7" vertical={false} />
                  <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#64748b' }} interval={0} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#64748b' }} />
                  <Tooltip cursor={{ fill: '#f8fafc' }} contentStyle={{ borderRadius: 12, border: '1px solid #e2e8f0', boxShadow: '0 4px 16px rgba(15,23,42,0.08)' }} />
                  <Bar dataKey="registrations" fill="url(#barBrand)" radius={[6, 6, 0, 0]} maxBarSize={48} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        {/* Upcoming events */}
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-4">Upcoming events</h2>
          {(!data.upcomingEvents || data.upcomingEvents.length === 0) ? (
            <Empty>No upcoming events scheduled.</Empty>
          ) : (
            <ul className="space-y-3">
              {data.upcomingEvents.map((ev) => (
                <li key={ev.id}>
                  <Link to={`/events/${ev.id}`} className="flex items-center justify-between gap-2 group">
                    <div className="min-w-0">
                      <p className="font-medium text-slate-800 truncate group-hover:text-indigo-700">{ev.name}</p>
                      <p className="text-xs text-slate-500">{formatDate(ev.eventDate)}</p>
                    </div>
                    <Badge color={STATUS_COLORS[ev.status]}>{ev.status}</Badge>
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </Card>
      </div>

      {/* Recent registrations feed */}
      <Card className="p-6">
        <h2 className="font-semibold text-slate-900 mb-4">Recent registrations</h2>
        {(!data.recentRegistrations || data.recentRegistrations.length === 0) ? (
          <Empty>No one has registered yet.</Empty>
        ) : (
          <ul className="divide-y divide-slate-100">
            {data.recentRegistrations.map((r) => (
              <li key={r.registrationCode} className="flex items-center justify-between gap-3 py-2.5 text-sm">
                <div className="min-w-0">
                  <span className="font-medium text-slate-800">{r.participantName || '—'}</span>
                  <span className="text-slate-500"> · {r.eventName}</span>
                </div>
                <div className="flex items-center gap-3 shrink-0">
                  <code className="text-xs text-slate-400">{r.registrationCode}</code>
                  <span className="text-xs text-slate-400">{formatWhen(r.createdAt)}</span>
                </div>
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  )
}

function Stat({ label, value, icon, accent = 'text-slate-900', tint = 'bg-slate-100' }) {
  return (
    <Card hover className="p-5">
      <div className="flex items-center gap-3">
        <span className={`inline-flex items-center justify-center w-10 h-10 rounded-xl text-xl ${tint}`}>
          {icon}
        </span>
        <span className="text-sm font-medium text-slate-500">{label}</span>
      </div>
      <p className={`mt-3 text-3xl font-extrabold tracking-tight ${accent}`}>{value ?? 0}</p>
    </Card>
  )
}

function Empty({ children }) {
  return <p className="text-sm text-slate-400 py-6 text-center">{children}</p>
}

function formatWhen(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  return d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' }) + ', ' +
    d.toLocaleTimeString(undefined, { hour: 'numeric', minute: '2-digit' })
}
