import api from './client'

// Thin wrappers around the event endpoints. Keeping API calls in one module
// keeps components clean and the request shapes in one place.
export const eventsApi = {
  list: () => api.get('/api/events').then((r) => r.data),
  get: (id) => api.get(`/api/events/${id}`).then((r) => r.data),
  create: (payload) => api.post('/api/events', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/api/events/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/api/events/${id}`).then((r) => r.data),

  publish: (id) => api.post(`/api/events/${id}/publish`).then((r) => r.data),
  unpublish: (id) => api.post(`/api/events/${id}/unpublish`).then((r) => r.data),
  closeRegistrations: (id) => api.post(`/api/events/${id}/close`).then((r) => r.data),
  reopenRegistrations: (id) => api.post(`/api/events/${id}/reopen`).then((r) => r.data),

  uploadBanner: (id, file) => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post(`/api/events/${id}/banner`, fd).then((r) => r.data)
  },
  uploadLogo: (id, file) => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post(`/api/events/${id}/logo`, fd).then((r) => r.data)
  },
}

// Shared small helpers for rendering events.
export const STATUS_COLORS = {
  DRAFT: 'slate',
  PUBLISHED: 'green',
  CLOSED: 'amber',
  CANCELLED: 'red',
  TAKEN_DOWN: 'red',
}

export function formatDate(d) {
  if (!d) return 'Date TBD'
  return new Date(d + 'T00:00:00').toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

export function formatTime(t) {
  if (!t) return ''
  const [h, m] = t.split(':')
  const date = new Date()
  date.setHours(+h, +m)
  return date.toLocaleTimeString(undefined, { hour: 'numeric', minute: '2-digit' })
}
