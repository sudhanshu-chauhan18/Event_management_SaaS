import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { eventsApi, formatDate, formatTime, STATUS_COLORS } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'

function Detail({ label, value }) {
  return (
    <div className="flex justify-between gap-4 border-b border-slate-100 py-2 text-sm">
      <dt className="text-slate-500">{label}</dt>
      <dd className="font-medium text-slate-800 text-right">{value || '—'}</dd>
    </div>
  )
}

export default function EventDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [event, setEvent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [deleting, setDeleting] = useState(false)

  useEffect(() => {
    eventsApi
      .get(id)
      .then(setEvent)
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  async function handleDelete() {
    if (!window.confirm('Delete this event? This cannot be undone.')) return
    setDeleting(true)
    try {
      await eventsApi.remove(id)
      navigate('/events')
    } catch (e) {
      setError(errorMessage(e))
      setDeleting(false)
    }
  }

  if (loading) return <PageLoader />
  if (error) return <Alert type="error">{error}</Alert>
  if (!event) return null

  return (
    <div className="space-y-6">
      <Link to="/events" className="text-sm text-slate-500 hover:text-slate-700">← All events</Link>

      {/* Header */}
      <Card className="overflow-hidden">
        <div className="h-40 bg-slate-100">
          {event.bannerUrl ? (
            <img src={event.bannerUrl} alt="" className="w-full h-full object-cover" />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-5xl text-slate-300">🎉</div>
          )}
        </div>
        <div className="p-6">
          <div className="flex items-start justify-between gap-4 flex-wrap">
            <div className="flex items-center gap-4">
              {event.logoUrl && (
                <img src={event.logoUrl} alt="" className="w-14 h-14 rounded-lg object-cover border -mt-12 bg-white shadow" />
              )}
              <div>
                <div className="flex items-center gap-3">
                  <h1 className="text-2xl font-bold text-slate-900">{event.name}</h1>
                  <Badge color={STATUS_COLORS[event.status]}>{event.status}</Badge>
                </div>
                <p className="text-slate-500 mt-1">
                  {formatDate(event.eventDate)}
                  {event.startTime && ` · ${formatTime(event.startTime)}`}
                  {event.endTime && ` – ${formatTime(event.endTime)}`}
                </p>
              </div>
            </div>
            <div className="flex gap-2">
              <Link to={`/events/${id}/edit`}>
                <Button variant="secondary">Edit</Button>
              </Link>
              <Button variant="danger" onClick={handleDelete} loading={deleting}>Delete</Button>
            </div>
          </div>
        </div>
      </Card>

      {/* Tabs placeholder — landing builder, form builder, tickets, participants
          are added as those phases land. */}
      <div className="flex gap-1 border-b border-slate-200 text-sm font-medium">
        <span className="px-4 py-2 border-b-2 border-indigo-600 text-indigo-700">Overview</span>
        <Link to={`/events/${id}/landing`} className="px-4 py-2 text-slate-600 hover:text-indigo-700">Landing page</Link>
        <Link to={`/events/${id}/form`} className="px-4 py-2 text-slate-600 hover:text-indigo-700">Registration form</Link>
        <Link to={`/events/${id}/tickets`} className="px-4 py-2 text-slate-600 hover:text-indigo-700">Tickets</Link>
        <span className="px-4 py-2 text-slate-400">Participants</span>
      </div>

      <div className="grid md:grid-cols-2 gap-6">
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-3">Details</h2>
          <dl>
            <Detail label="Category" value={event.category} />
            <Detail label="Mode" value={event.mode} />
            <Detail label={event.mode === 'ONLINE' ? 'Online link' : 'Venue'} value={event.mode === 'ONLINE' ? event.onlineUrl : event.venue} />
            <Detail label="Promo video" value={event.promoVideoUrl} />
          </dl>
        </Card>
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-3">Organizer & contact</h2>
          <dl>
            <Detail label="Organizer" value={event.organizerName} />
            <Detail label="Organizer email" value={event.organizerEmail} />
            <Detail label="Organizer phone" value={event.organizerPhone} />
            <Detail label="Contact email" value={event.contactEmail} />
            <Detail label="Contact phone" value={event.contactPhone} />
          </dl>
        </Card>
      </div>

      {event.description && (
        <Card className="p-6">
          <h2 className="font-semibold text-slate-900 mb-3">About</h2>
          <p className="text-slate-700 whitespace-pre-wrap">{event.description}</p>
        </Card>
      )}
    </div>
  )
}
