import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts'
import { dashboardApi } from '../../api/dashboard'
import { errorMessage } from '../../api/client'
import useDocumentTitle from '../../hooks/useDocumentTitle'
import { Alert, Badge, Button, Card, PageLoader, Select, TextInput } from '../../components/ui'

/**
 * Event management dashboard for one event (Module 9): headline stats, a ticket
 * breakdown and registrations-over-time chart, and a searchable / filterable
 * participant table with CSV export and a per-registration detail view.
 */
export default function EventParticipants() {
  const { id } = useParams()
  const [stats, setStats] = useState(null)
  const [participants, setParticipants] = useState([])
  const [loading, setLoading] = useState(true)
  const [listLoading, setListLoading] = useState(false)
  const [error, setError] = useState('')
  const [exporting, setExporting] = useState(false)

  const [q, setQ] = useState('')
  const [ticketId, setTicketId] = useState('')
  const [detail, setDetail] = useState(null)

  useDocumentTitle(stats ? `${stats.eventName} · Participants` : 'Participants')

  // Stats load once.
  useEffect(() => {
    dashboardApi
      .stats(id)
      .then(setStats)
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  // Participants reload on search/filter changes (debounced for the text query).
  useEffect(() => {
    const handle = setTimeout(() => {
      setListLoading(true)
      dashboardApi
        .participants(id, { q, ticketId })
        .then(setParticipants)
        .catch((e) => setError(errorMessage(e)))
        .finally(() => setListLoading(false))
    }, 250)
    return () => clearTimeout(handle)
  }, [id, q, ticketId])

  const dailyData = useMemo(
    () => (stats?.registrationsByDay || []).map((d) => ({
      date: new Date(d.date + 'T00:00:00').toLocaleDateString(undefined, { month: 'short', day: 'numeric' }),
      count: d.count,
    })),
    [stats],
  )

  async function handleExport() {
    setExporting(true)
    try {
      await dashboardApi.exportCsv(id)
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setExporting(false)
    }
  }

  if (loading) return <PageLoader />
  if (error && !stats) return <Alert type="error">{error}</Alert>
  if (!stats) return null

  const maxDaily = Math.max(1, ...dailyData.map((d) => d.count))
  const ticketOptions = (stats.ticketBreakdown || []).filter((t) => t.ticketCategoryId != null)

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <Link to={`/events/${id}`} className="text-sm text-slate-500 hover:text-slate-700">← {stats.eventName}</Link>
          <h1 className="text-2xl font-bold text-slate-900 mt-1">Participants</h1>
        </div>
        <Button variant="secondary" onClick={handleExport} loading={exporting} disabled={stats.totalRegistrations === 0}>
          ⬇ Export CSV
        </Button>
      </div>

      {error && <Alert type="error">{error}</Alert>}

      {/* Headline stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <Stat label="Registrations" value={stats.totalRegistrations} />
        <Stat label="Capacity" value={stats.maxRegistrations ?? '∞'} />
        <Stat
          label="Seats remaining"
          value={stats.seatsRemaining ?? '∞'}
          accent={stats.seatsRemaining === 0 ? 'text-red-600' : 'text-slate-900'}
        />
        <Stat label="Ticket types" value={ticketOptions.length} />
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        {/* Registrations over time */}
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-4">Registrations over time</h2>
          {dailyData.length === 0 ? (
            <Empty>No registrations yet.</Empty>
          ) : (
            <div className="h-56">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={dailyData} margin={{ top: 4, right: 8, left: -20, bottom: 4 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#eef2f7" vertical={false} />
                  <XAxis dataKey="date" tick={{ fontSize: 12, fill: '#64748b' }} />
                  <YAxis allowDecimals={false} domain={[0, maxDaily]} tick={{ fontSize: 12, fill: '#64748b' }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="count" stroke="#4f46e5" strokeWidth={2} dot={{ r: 3 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        {/* Ticket breakdown */}
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-4">By ticket type</h2>
          {(stats.ticketBreakdown || []).length === 0 ? (
            <Empty>No tickets configured.</Empty>
          ) : (
            <ul className="space-y-3">
              {stats.ticketBreakdown.map((t) => {
                const pct = stats.totalRegistrations > 0
                  ? Math.round((t.count / stats.totalRegistrations) * 100) : 0
                return (
                  <li key={t.ticketCategoryId ?? 'none'}>
                    <div className="flex items-center justify-between text-sm mb-1">
                      <span className="font-medium text-slate-700">{t.name}</span>
                      <span className="text-slate-500">
                        {t.count}{t.capacity != null && ` / ${t.capacity}`}
                      </span>
                    </div>
                    <div className="h-2 rounded-full bg-slate-100 overflow-hidden">
                      <div className="h-full bg-indigo-500 rounded-full" style={{ width: `${pct}%` }} />
                    </div>
                  </li>
                )
              })}
            </ul>
          )}
        </Card>
      </div>

      {/* Participant table */}
      <Card className="p-6">
        <div className="flex items-center justify-between gap-3 flex-wrap mb-4">
          <h2 className="font-semibold text-slate-900">
            All participants {listLoading && <span className="text-xs text-slate-400">· loading…</span>}
          </h2>
          <div className="flex items-center gap-2 flex-wrap">
            <TextInput
              placeholder="Search name, email or ID…"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              className="w-56"
            />
            {ticketOptions.length > 0 && (
              <Select value={ticketId} onChange={(e) => setTicketId(e.target.value)} className="w-44">
                <option value="">All tickets</option>
                {ticketOptions.map((t) => (
                  <option key={t.ticketCategoryId} value={t.ticketCategoryId}>{t.name}</option>
                ))}
              </Select>
            )}
          </div>
        </div>

        {participants.length === 0 ? (
          <Empty>{q || ticketId ? 'No participants match your filters.' : 'No registrations yet.'}</Empty>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-slate-500 border-b border-slate-200">
                  <th className="py-2 pr-3 font-medium">Name</th>
                  <th className="py-2 pr-3 font-medium">Email</th>
                  <th className="py-2 pr-3 font-medium">Phone</th>
                  <th className="py-2 pr-3 font-medium">Ticket</th>
                  <th className="py-2 pr-3 font-medium">Registration ID</th>
                  <th className="py-2 pr-3 font-medium">Status</th>
                  <th className="py-2 font-medium"></th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {participants.map((p) => (
                  <tr key={p.id} className="hover:bg-slate-50">
                    <td className="py-2.5 pr-3 font-medium text-slate-800">{p.participantName || '—'}</td>
                    <td className="py-2.5 pr-3 text-slate-600">{p.participantEmail || '—'}</td>
                    <td className="py-2.5 pr-3 text-slate-600">{p.participantPhone || '—'}</td>
                    <td className="py-2.5 pr-3">{p.ticketName ? <Badge color="indigo">{p.ticketName}</Badge> : '—'}</td>
                    <td className="py-2.5 pr-3"><code className="text-xs text-slate-500">{p.registrationCode}</code></td>
                    <td className="py-2.5 pr-3">
                      <Badge color={p.status === 'CONFIRMED' ? 'green' : 'red'}>{p.status}</Badge>
                    </td>
                    <td className="py-2.5 text-right">
                      <button onClick={() => setDetail(p)} className="text-indigo-600 hover:underline text-xs font-medium">
                        View
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {detail && <DetailModal participant={detail} onClose={() => setDetail(null)} />}
    </div>
  )
}

function Stat({ label, value, accent = 'text-slate-900' }) {
  return (
    <Card className="p-5">
      <span className="text-sm text-slate-500">{label}</span>
      <p className={`mt-1 text-3xl font-bold ${accent}`}>{value}</p>
    </Card>
  )
}

function Empty({ children }) {
  return <p className="text-sm text-slate-400 py-6 text-center">{children}</p>
}

/** Modal showing the full submitted form snapshot for one registration. */
function DetailModal({ participant, onClose }) {
  const answers = Array.isArray(participant.answers) ? participant.answers : []
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4" onClick={onClose}>
      <Card className="w-full max-w-lg max-h-[85vh] overflow-y-auto p-6" >
        <div className="flex items-start justify-between gap-3 mb-4" onClick={(e) => e.stopPropagation()}>
          <div>
            <h3 className="font-semibold text-slate-900">{participant.participantName || 'Registration'}</h3>
            <code className="text-xs text-slate-500">{participant.registrationCode}</code>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600 text-xl leading-none">×</button>
        </div>
        <dl className="space-y-3" onClick={(e) => e.stopPropagation()}>
          {participant.ticketName && (
            <div className="flex justify-between gap-4 border-b border-slate-100 pb-2 text-sm">
              <dt className="text-slate-500">Ticket</dt>
              <dd className="font-medium text-slate-800 text-right">{participant.ticketName}</dd>
            </div>
          )}
          {answers.length === 0 ? (
            <p className="text-sm text-slate-400">No answer data stored.</p>
          ) : (
            answers.map((a, i) => (
              <div key={i} className="flex justify-between gap-4 border-b border-slate-100 pb-2 text-sm">
                <dt className="text-slate-500">{a.label}</dt>
                <dd className="font-medium text-slate-800 text-right break-words">{renderValue(a.value)}</dd>
              </div>
            ))
          )}
        </dl>
      </Card>
    </div>
  )
}

function renderValue(value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join(', ')
  return String(value)
}
