import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { publicApi } from '../../api/public'
import { errorMessage } from '../../api/client'
import { formatPrice } from '../../api/tickets'
import { Badge, Card, PageLoader } from '../../components/ui'
import LandingRenderer from '../../components/landing/LandingRenderer'
import FormRenderer from '../../components/form/FormRenderer'

/**
 * The anonymous public event page served at /e/:slug. Reuses LandingRenderer and
 * FormRenderer so the published page is identical to the organizer's preview.
 * Only PUBLISHED events resolve; anything else 404s from the API.
 *
 * Registration submission is wired to the public endpoint in Phase 8; for now the
 * form renders and validates client-side.
 */
export default function PublicEventPage() {
  const { slug } = useParams()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [notFound, setNotFound] = useState(false)

  useEffect(() => {
    publicApi
      .getEvent(slug)
      .then(setData)
      .catch((e) => {
        console.error(errorMessage(e))
        setNotFound(true)
      })
      .finally(() => setLoading(false))
  }, [slug])

  if (loading) return <PageLoader />

  if (notFound || !data) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50 px-6">
        <div className="text-center">
          <div className="text-5xl mb-3">🔍</div>
          <h1 className="text-xl font-bold text-slate-900">Event not available</h1>
          <p className="text-slate-500 mt-1">
            This event may be unpublished or the link is incorrect.
          </p>
        </div>
      </div>
    )
  }

  const activeTickets = (data.tickets || []).filter((t) => t.active)
  const primary = data.landing?.primaryColor || '#4f46e5'

  return (
    <div className="min-h-screen">
      <LandingRenderer landing={data.landing} event={data.event}>
        <Card className="p-6 shadow-lg space-y-5">
          <h2 className="font-semibold text-slate-900 text-center">Register for this event</h2>

          {activeTickets.length > 0 && (
            <div className="grid sm:grid-cols-2 gap-3">
              {activeTickets.map((t) => (
                <div key={t.id} className="rounded-lg border border-slate-200 p-3">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-medium text-slate-800">{t.name}</span>
                    <span className="font-semibold" style={{ color: primary }}>{formatPrice(t.price)}</span>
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

          <FormRenderer fields={data.formFields || []} theme={{ primary }} />
        </Card>
      </LandingRenderer>
    </div>
  )
}
