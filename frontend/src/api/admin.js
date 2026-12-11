import api from './client'

// Platform admin panel (Module 10). Every endpoint is ROLE_ADMIN-gated server-side;
// the JWT travels via the shared axios client.
export const adminApi = {
  stats: () => api.get('/api/admin/stats').then((r) => r.data),
  organizations: () => api.get('/api/admin/organizations').then((r) => r.data),
  events: () => api.get('/api/admin/events').then((r) => r.data),

  deactivateOrg: (id) => api.post(`/api/admin/organizations/${id}/deactivate`).then((r) => r.data),
  activateOrg: (id) => api.post(`/api/admin/organizations/${id}/activate`).then((r) => r.data),

  takedownEvent: (id) => api.post(`/api/admin/events/${id}/takedown`).then((r) => r.data),
  restoreEvent: (id) => api.post(`/api/admin/events/${id}/restore`).then((r) => r.data),
}
