import { useEffect, useState } from 'react'
import { adminApi } from '../../api/admin'
import { errorMessage } from '../../api/client'
import useDocumentTitle from '../../hooks/useDocumentTitle'
import { formatDate, STATUS_COLORS } from '../../api/events'
import { publicUrl } from '../../api/public'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'

/**
 * Platform admin panel (Module 10, bonus). The seeded admin sees every
 * organization and event across the platform, can deactivate/reactivate org
 * accounts, and can take down / restore events. All actions hit ROLE_ADMIN-gated
 * endpoints; this page is itself reachable only by an ADMIN (ProtectedRoute).
 */
export default function AdminPanel() {
  useDocumentTitle('Admin panel')
  const [stats, setStats] = useState(null)
  const [orgs, setOrgs] = useState([])
  const [events, setEvents] = useState([])
  const [tab, setTab] = useState('events')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [busyId, setBusyId] = useState(null)

  function loadAll() {
    return Promise.all([adminApi.stats(), adminApi.organizations(), adminApi.events()])
      .then(([s, o, e]) => { setStats(s); setOrgs(o); setEvents(e) })
      .catch((e) => setError(errorMessage(e)))
  }

  useEffect(() => {
    loadAll().finally(() => setLoading(false))
  }, [])

  async function act(fn, id) {
    setBusyId(id)
    setError('')
    try {
      await fn(id)
      await loadAll()
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setBusyId(null)
    }
  }

  if (loading) return <PageLoader />
  if (!stats) return <Alert type="error">{error || 'Could not load the admin panel.'}</Alert>

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Admin panel</h1>
        <p className="text-slate-500 mt-1">Platform-wide moderation across all organizations.</p>
      </div>

      {error && <Alert type="error">{error}</Alert>}

      {/* Platform stats */}
      <div className="grid grid-cols-2 lg:grid-cols-5 gap-4">
        <Stat label="Organizations" value={stats.totalOrganizations} />
        <Stat label="Active orgs" value={stats.activeOrganizations} />
        <Stat label="Events" value={stats.totalEvents} />
        <Stat label="Published" value={stats.publishedEvents} accent="text-green-600" />
        <Stat label="Registrations" value={stats.totalRegistrations} accent="text-indigo-600" />
      </div>

      {/* Tabs */}
      <div className="flex gap-1 border-b border-slate-200 text-sm font-medium">
        <TabButton active={tab === 'events'} onClick={() => setTab('events')}>Events ({events.length})</TabButton>
        <TabButton active={tab === 'orgs'} onClick={() => setTab('orgs')}>Organizations ({orgs.length})</TabButton>
      </div>

      {tab === 'events' ? (
        <Card className="p-6">
          {events.length === 0 ? (
            <Empty>No events on the platform yet.</Empty>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-slate-500 border-b border-slate-200">
                    <th className="py-2 pr-3 font-medium">Event</th>
                    <th className="py-2 pr-3 font-medium">Organization</th>
                    <th className="py-2 pr-3 font-medium">Date</th>
                    <th className="py-2 pr-3 font-medium">Status</th>
                    <th className="py-2 pr-3 font-medium">Regs</th>
                    <th className="py-2 font-medium text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {events.map((e) => (
                    <tr key={e.id} className="hover:bg-slate-50">
                      <td className="py-2.5 pr-3">
                        <span className="font-medium text-slate-800">{e.name}</span>
                        {e.publicSlug && (e.status === 'PUBLISHED' || e.status === 'CLOSED') && (
                          <a href={publicUrl(e.publicSlug)} target="_blank" rel="noreferrer"
                            className="ml-2 text-xs text-indigo-600 hover:underline">view ↗</a>
                        )}
                      </td>
                      <td className="py-2.5 pr-3 text-slate-600">{e.organizationName}</td>
                      <td className="py-2.5 pr-3 text-slate-600">{formatDate(e.eventDate)}</td>
                      <td className="py-2.5 pr-3"><Badge color={STATUS_COLORS[e.status]}>{e.status}</Badge></td>
                      <td className="py-2.5 pr-3 text-slate-600">{e.registrationCount}</td>
                      <td className="py-2.5 text-right">
                        {e.status === 'TAKEN_DOWN' ? (
                          <Button size="sm" variant="secondary" loading={busyId === e.id}
                            onClick={() => act(adminApi.restoreEvent, e.id)}>Restore</Button>
                        ) : (
                          <Button size="sm" variant="danger" loading={busyId === e.id}
                            onClick={() => act(adminApi.takedownEvent, e.id)}>Take down</Button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      ) : (
        <Card className="p-6">
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-slate-500 border-b border-slate-200">
                  <th className="py-2 pr-3 font-medium">Organization</th>
                  <th className="py-2 pr-3 font-medium">Email</th>
                  <th className="py-2 pr-3 font-medium">Events</th>
                  <th className="py-2 pr-3 font-medium">Regs</th>
                  <th className="py-2 pr-3 font-medium">Status</th>
                  <th className="py-2 font-medium text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {orgs.map((o) => {
                  const isAdmin = o.role === 'ADMIN'
                  return (
                    <tr key={o.id} className="hover:bg-slate-50">
                      <td className="py-2.5 pr-3 font-medium text-slate-800">
                        {o.name} {isAdmin && <Badge color="indigo">ADMIN</Badge>}
                      </td>
                      <td className="py-2.5 pr-3 text-slate-600">{o.email}</td>
                      <td className="py-2.5 pr-3 text-slate-600">{o.eventCount}</td>
                      <td className="py-2.5 pr-3 text-slate-600">{o.registrationCount}</td>
                      <td className="py-2.5 pr-3">
                        <Badge color={o.active ? 'green' : 'red'}>{o.active ? 'Active' : 'Deactivated'}</Badge>
                      </td>
                      <td className="py-2.5 text-right">
                        {isAdmin ? (
                          <span className="text-xs text-slate-400">—</span>
                        ) : o.active ? (
                          <Button size="sm" variant="danger" loading={busyId === o.id}
                            onClick={() => act(adminApi.deactivateOrg, o.id)}>Deactivate</Button>
                        ) : (
                          <Button size="sm" variant="secondary" loading={busyId === o.id}
                            onClick={() => act(adminApi.activateOrg, o.id)}>Reactivate</Button>
                        )}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </Card>
      )}
    </div>
  )
}

function Stat({ label, value, accent = 'text-slate-900' }) {
  return (
    <Card className="p-5">
      <span className="text-sm text-slate-500">{label}</span>
      <p className={`mt-1 text-3xl font-bold ${accent}`}>{value ?? 0}</p>
    </Card>
  )
}

function TabButton({ active, onClick, children }) {
  return (
    <button onClick={onClick}
      className={`px-4 py-2 ${active ? 'border-b-2 border-indigo-600 text-indigo-700' : 'text-slate-600 hover:text-indigo-700'}`}>
      {children}
    </button>
  )
}

function Empty({ children }) {
  return <p className="text-sm text-slate-400 py-6 text-center">{children}</p>
}
