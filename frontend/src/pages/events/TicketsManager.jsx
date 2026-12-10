import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ticketsApi, formatPrice } from '../../api/tickets'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'
import TicketEditor from '../../components/ticket/TicketEditor'

/**
 * Module 6 — ticket categories & capacity. Organizers create ticket types
 * (free or paid), set a per-type capacity limit (or leave it unlimited), reorder
 * them, and activate/deactivate. Availability and sold-out state are shown from
 * the server-computed fields (tickets are issued at registration in Phase 8).
 */
export default function TicketsManager() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [tickets, setTickets] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [expanded, setExpanded] = useState(null) // ticket id or 'new'
  const [saving, setSaving] = useState(null)

  useEffect(() => {
    Promise.all([eventsApi.get(id), ticketsApi.list(id)])
      .then(([ev, ts]) => {
        setEvent(ev)
        setTickets(ts)
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  function flash(msg) {
    setNotice(msg)
    setTimeout(() => setNotice(''), 2500)
  }

  async function saveTicket(ticketId, payload) {
    setSaving(ticketId)
    setError('')
    try {
      if (ticketId === 'new') {
        await ticketsApi.add(id, payload)
        flash('Ticket added')
      } else {
        await ticketsApi.update(id, ticketId, payload)
        flash('Ticket saved')
      }
      setTickets(await ticketsApi.list(id))
      setExpanded(null)
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setSaving(null)
    }
  }

  async function removeTicket(ticket) {
    if (!window.confirm(`Remove “${ticket.name}”?`)) return
    setError('')
    try {
      await ticketsApi.remove(id, ticket.id)
      setTickets(await ticketsApi.list(id))
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function move(index, dir) {
    const ids = tickets.map((t) => t.id)
    const target = index + dir
    if (target < 0 || target >= ids.length) return
    ;[ids[index], ids[target]] = [ids[target], ids[index]]
    try {
      setTickets(await ticketsApi.reorder(id, ids))
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  if (loading) return <PageLoader />
  if (error && !tickets.length && !event) return <Alert type="error">{error}</Alert>

  const blankTicket = { name: '', price: 0, capacity: '', active: true }
  const totalCapacity = tickets.reduce((sum, t) => (t.capacity == null ? sum : sum + t.capacity), 0)
  const hasUnlimited = tickets.some((t) => t.capacity == null)

  return (
    <div className="space-y-6">
      <div>
        <Link to={`/events/${id}`} className="text-sm text-slate-500 hover:text-slate-700">← Back to event</Link>
        <h1 className="text-2xl font-bold text-slate-900 mt-1">Tickets & capacity</h1>
        <p className="text-slate-500">Create ticket types and set how many are available for “{event?.name}”.</p>
      </div>

      {error && <Alert type="error">{error}</Alert>}
      {notice && <Alert type="success">{notice}</Alert>}

      <Card className="p-6 space-y-4">
        <div className="flex items-center justify-between flex-wrap gap-2">
          <div>
            <h2 className="font-semibold text-slate-900">Ticket categories</h2>
            <p className="text-xs text-slate-500">
              Total capacity: {hasUnlimited ? 'Unlimited' : totalCapacity.toLocaleString('en-IN')}
            </p>
          </div>
          <Button variant="secondary" onClick={() => setExpanded(expanded === 'new' ? null : 'new')}>
            {expanded === 'new' ? 'Cancel' : '+ Add ticket'}
          </Button>
        </div>

        {expanded === 'new' && (
          <div className="rounded-lg border border-indigo-200 bg-indigo-50/40 p-4">
            <TicketEditor ticket={blankTicket} saving={saving === 'new'}
              onSave={(payload) => saveTicket('new', payload)} />
          </div>
        )}

        <div className="space-y-3">
          {tickets.map((ticket, index) => (
            <div key={ticket.id} className="rounded-lg border border-slate-200">
              <div className="flex items-center justify-between gap-2 px-4 py-3">
                <button className="flex items-center gap-3 text-left flex-1"
                  onClick={() => setExpanded(expanded === ticket.id ? null : ticket.id)}>
                  <span className="text-slate-400">{expanded === ticket.id ? '▾' : '▸'}</span>
                  <div>
                    <div className="flex items-center gap-2 flex-wrap">
                      <span className="font-medium text-slate-800">{ticket.name}</span>
                      <Badge color={ticket.free ? 'green' : 'indigo'}>{formatPrice(ticket.price)}</Badge>
                      {!ticket.active && <Badge color="slate">Inactive</Badge>}
                      {ticket.soldOut && <Badge color="red">Sold out</Badge>}
                    </div>
                    <p className="text-xs text-slate-500 mt-0.5">
                      {ticket.capacity == null
                        ? 'Unlimited capacity'
                        : `${ticket.sold} / ${ticket.capacity} sold · ${ticket.available} left`}
                    </p>
                  </div>
                </button>
                <div className="flex items-center gap-1">
                  <button title="Move up" onClick={() => move(index, -1)} disabled={index === 0}
                    className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↑</button>
                  <button title="Move down" onClick={() => move(index, 1)} disabled={index === tickets.length - 1}
                    className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↓</button>
                  <button title="Delete" onClick={() => removeTicket(ticket)}
                    className="px-2 py-1 text-slate-500 hover:text-red-600">🗑</button>
                </div>
              </div>
              {expanded === ticket.id && (
                <div className="border-t border-slate-100 p-4">
                  <TicketEditor ticket={ticket} saving={saving === ticket.id}
                    onSave={(payload) => saveTicket(ticket.id, payload)} />
                </div>
              )}
            </div>
          ))}
          {!tickets.length && (
            <p className="text-sm text-slate-500">No ticket categories yet — add your first above.</p>
          )}
        </div>
      </Card>
    </div>
  )
}
