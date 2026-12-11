import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { eventsApi, formatDate, formatTime, STATUS_COLORS } from '../../api/events'
import { errorMessage } from '../../api/client'
import useDocumentTitle from '../../hooks/useDocumentTitle'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'

export default function EventsList() {
  useDocumentTitle('Events')
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    eventsApi
      .list()
      .then(setEvents)
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <PageLoader />

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Events</h1>
          <p className="text-slate-500 mt-1">Create and manage your events.</p>
        </div>
        <Link to="/events/new">
          <Button size="lg">+ Create event</Button>
        </Link>
      </div>

      <Alert type="error">{error}</Alert>

      {events.length === 0 ? (
        <Card className="p-12 text-center">
          <div className="mx-auto w-14 h-14 rounded-full bg-indigo-50 flex items-center justify-center text-2xl mb-4">
            🗓️
          </div>
          <h3 className="font-semibold text-slate-900">No events yet</h3>
          <p className="text-slate-500 mt-1 mb-5">Create your first event to get started.</p>
          <Link to="/events/new">
            <Button>+ Create your first event</Button>
          </Link>
        </Card>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
          {events.map((ev) => (
            <Link key={ev.id} to={`/events/${ev.id}`}>
              <Card hover className="overflow-hidden h-full flex flex-col">
                <div className="h-32 bg-gradient-to-br from-slate-100 to-slate-200 relative">
                  {ev.bannerUrl ? (
                    <img src={ev.bannerUrl} alt="" className="w-full h-full object-cover" />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center text-slate-300 text-4xl">
                      🎉
                    </div>
                  )}
                  <div className="absolute top-2 right-2">
                    <Badge color={STATUS_COLORS[ev.status]} dot>{ev.status}</Badge>
                  </div>
                </div>
                <div className="p-4 flex-1 flex flex-col">
                  <h3 className="font-semibold text-slate-900 line-clamp-1">{ev.name}</h3>
                  <p className="text-sm text-slate-500 mt-1">
                    {formatDate(ev.eventDate)} {ev.startTime && `· ${formatTime(ev.startTime)}`}
                  </p>
                  <div className="mt-3 flex items-center gap-2 text-xs text-slate-500">
                    <Badge color="indigo">{ev.mode}</Badge>
                    {ev.category && <span>{ev.category}</span>}
                  </div>
                </div>
              </Card>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}
