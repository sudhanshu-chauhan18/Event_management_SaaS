import { useEffect, useMemo, useState } from 'react'
import { useParams } from 'react-router-dom'
import { publicApi } from '../../api/public'
import { errorMessage } from '../../api/client'
import useDocumentTitle from '../../hooks/useDocumentTitle'
import { formatPrice } from '../../api/tickets'
import { Badge, Card, PageLoader } from '../../components/ui'
import LandingRenderer from '../../components/landing/LandingRenderer'
import FormRenderer from '../../components/form/FormRenderer'

/**
 * The anonymous public event page served at /e/:slug. Reuses LandingRenderer and
 * FormRenderer so the published page is identical to the organizer's preview.
 * PUBLISHED and CLOSED events resolve; anything else 404s from the API.
 *
 * Phase 8 wires the real registration flow: pick a ticket (when the event has
 * active categories), submit the form to the public endpoint, then show a
 * confirmation screen with the unique code and a downloadable QR ticket. When
 * registration is closed/full/outside its window the API says so and we show the
 * reason instead of the form.
 */
export default function PublicEventPage() {
  const { slug } = useParams()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [notFound, setNotFound] = useState(false)

  // ----- Registration state -----
  const [selectedTicketId, setSelectedTicketId] = useState(null)
  const [confirmation, setConfirmation] = useState(null)

  useDocumentTitle(data?.event?.name)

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

  const activeTickets = useMemo(
    () => (data?.tickets || []).filter((t) => t.active),
    [data],
  )

  // Default the ticket choice to the first category that still has seats.
  useEffect(() => {
    if (!activeTickets.length) return
    const firstOpen = activeTickets.find((t) => !t.soldOut) || activeTickets[0]
    setSelectedTicketId((cur) => cur ?? firstOpen.id)
  }, [activeTickets])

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

  const primary = data.landing?.primaryColor || '#4f46e5'
  const canRegister = data.registrationOpen

  /** Posts the registration and, on success, swaps the form for the confirmation. */
  async function handleRegister(values) {
    if (activeTickets.length && !selectedTicketId) {
      throw new Error('Please choose a ticket category.')
    }
    try {
      const result = await publicApi.register(slug, {
        ticketCategoryId: selectedTicketId || null,
        answers: values,
      })
      setConfirmation(result)
      window.scrollTo({ top: 0, behavior: 'smooth' })
    } catch (e) {
      // Re-throw as a plain Error so FormRenderer surfaces the message inline.
      throw new Error(errorMessage(e))
    }
  }

  // ----- Confirmation screen -----
  if (confirmation) {
    const qrSrc = confirmation.qrUrl || publicApi.qrUrl(confirmation.registrationCode)
    return (
      <div className="min-h-screen">
        <LandingRenderer landing={data.landing} event={data.event}>
          <Card className="p-6 shadow-lg text-center space-y-5">
            <div>
              <div className="text-4xl mb-2">🎉</div>
              <h2 className="text-lg font-bold text-slate-900">You're registered!</h2>
              <p className="text-slate-500 text-sm mt-1">
                A confirmation has been sent to{' '}
                <span className="font-medium text-slate-700">{confirmation.participantEmail}</span>.
              </p>
            </div>

            <div className="rounded-lg bg-slate-50 border border-slate-200 p-4 text-left space-y-1.5 text-sm">
              <Row label="Registration ID" value={confirmation.registrationCode} mono />
              <Row label="Event" value={confirmation.eventName} />
              {confirmation.ticketName && <Row label="Ticket" value={confirmation.ticketName} />}
              <Row label="Name" value={confirmation.participantName} />
            </div>

            <div className="flex flex-col items-center gap-2">
              <p className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                Your entry ticket
              </p>
              <img
                src={qrSrc}
                alt={`QR ticket for ${confirmation.registrationCode}`}
                className="w-44 h-44 rounded-lg border border-slate-200 bg-white"
              />
              <a
                href={qrSrc}
                download={`ticket-${confirmation.registrationCode}.png`}
                className="text-sm font-semibold hover:underline"
                style={{ color: primary }}
              >
                Download QR ticket
              </a>
            </div>

            <p className="text-xs text-slate-400">
              Show this QR code at the entrance. Keep your registration ID handy.
            </p>
          </Card>
        </LandingRenderer>
      </div>
    )
  }

  // ----- Registration form -----
  const ticketSelector = activeTickets.length > 0 && (
    <fieldset className="space-y-3">
      <legend className="text-sm font-medium text-slate-700 mb-1">Choose your ticket *</legend>
      <div className="grid sm:grid-cols-2 gap-3">
        {activeTickets.map((t) => {
          const selected = selectedTicketId === t.id
          return (
            <label
              key={t.id}
              className={`rounded-lg border p-3 cursor-pointer transition ${
                t.soldOut
                  ? 'opacity-60 cursor-not-allowed border-slate-200'
                  : selected
                    ? 'border-transparent ring-2'
                    : 'border-slate-200 hover:border-slate-300'
              }`}
              style={selected && !t.soldOut ? { '--tw-ring-color': primary } : undefined}
            >
              <div className="flex items-start gap-2">
                <input
                  type="radio"
                  name="ticket"
                  className="mt-1"
                  disabled={t.soldOut || !canRegister}
                  checked={selected}
                  onChange={() => setSelectedTicketId(t.id)}
                />
                <div className="flex-1">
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
              </div>
            </label>
          )
        })}
      </div>
    </fieldset>
  )

  return (
    <div className="min-h-screen">
      <LandingRenderer landing={data.landing} event={data.event}>
        <Card className="p-6 shadow-lg space-y-5">
          <div className="text-center">
            <h2 className="font-semibold text-slate-900">Register for this event</h2>
            {canRegister && data.seatsRemaining != null && (
              <p className="text-xs text-slate-500 mt-1">{data.seatsRemaining} spots remaining</p>
            )}
          </div>

          {canRegister ? (
            <FormRenderer
              fields={data.formFields || []}
              theme={{ primary }}
              onSubmit={handleRegister}
              suppressDoneScreen
              beforeFields={ticketSelector}
            />
          ) : (
            <div className="rounded-lg bg-amber-50 border border-amber-200 px-4 py-6 text-center">
              <div className="text-2xl mb-1">🔒</div>
              <p className="font-semibold text-amber-800">Registration is closed</p>
              <p className="text-sm text-amber-700 mt-1">
                {data.registrationMessage || 'This event is not accepting registrations right now.'}
              </p>
            </div>
          )}
        </Card>
      </LandingRenderer>
    </div>
  )
}

function Row({ label, value, mono = false }) {
  return (
    <div className="flex items-center justify-between gap-3">
      <span className="text-slate-500">{label}</span>
      <span className={`text-slate-900 font-medium ${mono ? 'font-mono' : ''}`}>{value}</span>
    </div>
  )
}
