import api from './client'

export const ticketsApi = {
  list: (eventId) =>
    api.get(`/api/events/${eventId}/tickets`).then((r) => r.data),
  add: (eventId, ticket) =>
    api.post(`/api/events/${eventId}/tickets`, ticket).then((r) => r.data),
  update: (eventId, ticketId, ticket) =>
    api.put(`/api/events/${eventId}/tickets/${ticketId}`, ticket).then((r) => r.data),
  remove: (eventId, ticketId) =>
    api.delete(`/api/events/${eventId}/tickets/${ticketId}`).then((r) => r.data),
  reorder: (eventId, ticketIds) =>
    api.put(`/api/events/${eventId}/tickets/reorder`, { ticketIds }).then((r) => r.data),
}

/** Format a ticket price for display (₹), or "Free" when zero. */
export function formatPrice(price) {
  const n = Number(price)
  if (!n) return 'Free'
  return `₹${n.toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })}`
}
