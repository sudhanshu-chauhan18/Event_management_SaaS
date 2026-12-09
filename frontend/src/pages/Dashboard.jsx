import { useAuth } from '../context/AuthContext'
import { Card } from '../components/ui'

// Phase 1 placeholder. Phase 2 replaces this with real stats (totals, upcoming
// events, recent registrations).
export default function Dashboard() {
  const { org } = useAuth()
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Welcome, {org?.name} 👋</h1>
        <p className="text-slate-500 mt-1">Here&apos;s your organization dashboard.</p>
      </div>

      <Card className="p-6">
        <h2 className="font-semibold text-slate-900 mb-4">Organization profile</h2>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-x-8 gap-y-3 text-sm">
          <div className="flex justify-between border-b border-slate-100 pb-2">
            <dt className="text-slate-500">Email</dt>
            <dd className="font-medium text-slate-800">{org?.email}</dd>
          </div>
          <div className="flex justify-between border-b border-slate-100 pb-2">
            <dt className="text-slate-500">Phone</dt>
            <dd className="font-medium text-slate-800">{org?.phone}</dd>
          </div>
          <div className="flex justify-between border-b border-slate-100 pb-2 sm:col-span-2">
            <dt className="text-slate-500">About</dt>
            <dd className="font-medium text-slate-800 text-right">{org?.description || '—'}</dd>
          </div>
        </dl>
      </Card>
    </div>
  )
}
