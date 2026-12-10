import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { landingApi } from '../../api/landing'
import { formFieldsApi } from '../../api/formFields'
import { ticketsApi, formatPrice } from '../../api/tickets'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'
import LandingRenderer from '../../components/landing/LandingRenderer'
import FormRenderer from '../../components/form/FormRenderer'

/**
 * Full-page preview of the landing page before publishing. Renders the exact same
 * LandingRenderer the public page will use, so "what you see is what visitors get".
 */
export default function LandingPreview() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [landing, setLanding] = useState(null)
  const [fields, setFields] = useState([])
  const [tickets, setTickets] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([eventsApi.get(id), landingApi.get(id), formFieldsApi.list(id), ticketsApi.list(id)])
      .then(([ev, lp, fs, ts]) => {
        setEvent(ev)
        setLanding(lp)
        setFields(fs)
        setTickets(ts)
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return <PageLoader />
  if (error) return <Alert type="error">{error}</Alert>

  return (
    <div className="-mx-4 sm:-mx-6 -my-8">
      {/* Preview toolbar */}
      <div className="sticky top-16 z-20 bg-amber-50 border-y border-amber-200 px-4 py-2 flex items-center justify-between">
        <span className="text-sm text-amber-800 font-medium">Preview — this is how your public page will look</span>
        <Link to={`/events/${id}/landing`}>
          <Button size="sm" variant="secondary">← Back to editor</Button>
        </Link>
      </div>
      <LandingRenderer landing={landing} event={event}>
        <Card className="p-6 shadow-lg space-y-5">
          <h2 className="font-semibold text-slate-900 text-center">Register for this event</h2>

          {/* Ticket options (Module 6) */}
          {tickets.filter((t) => t.active).length > 0 && (
            <div className="grid sm:grid-cols-2 gap-3">
              {tickets.filter((t) => t.active).map((t) => (
                <div key={t.id} className="rounded-lg border border-slate-200 p-3">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-medium text-slate-800">{t.name}</span>
                    <span className="font-semibold" style={{ color: landing?.primaryColor || '#4f46e5' }}>
                      {formatPrice(t.price)}
                    </span>
                  </div>
                  {t.description && <p className="text-xs text-slate-500 mt-1">{t.description}</p>}
                  <div className="mt-2">
                    {t.soldOut
                      ? <Badge color="red">Sold out</Badge>
                      : t.available != null
                        ? <Badge color="green">{t.available} left</Badge>
                        : <Badge color="slate">Available</Badge>}
                  </div>
                </div>
              ))}
            </div>
          )}

          <FormRenderer fields={fields} theme={{ primary: landing?.primaryColor }} />
        </Card>
      </LandingRenderer>
    </div>
  )
}
