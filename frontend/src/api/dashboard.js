import api from './client'

// Organizer analytics (Module 2 + 9). All endpoints are JWT-authenticated via the
// shared axios client, which attaches the token automatically.
export const dashboardApi = {
  /** Module 2 — organization-wide dashboard. */
  org: () => api.get('/api/dashboard').then((r) => r.data),

  /** Module 9 — participant list for one event, with optional search/filter. */
  participants: (eventId, { q, ticketId } = {}) =>
    api
      .get(`/api/events/${eventId}/registrations`, { params: { q: q || undefined, ticketId: ticketId || undefined } })
      .then((r) => r.data),

  /** Module 9 — per-event stats for the charts. */
  stats: (eventId) => api.get(`/api/events/${eventId}/stats`).then((r) => r.data),

  /**
   * Module 9 — download the CSV export. Fetched as a blob (not a plain link) so the
   * JWT travels in the Authorization header, then saved client-side.
   */
  exportCsv: async (eventId, filename = `participants-event-${eventId}.csv`) => {
    const res = await api.get(`/api/events/${eventId}/registrations/export`, { responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
  },
}
