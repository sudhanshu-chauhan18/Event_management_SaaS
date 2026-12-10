import api from './client'

// Anonymous public endpoint — no auth header needed, but the shared axios
// instance simply won't attach one when there's no token.
export const publicApi = {
  getEvent: (slug) => api.get(`/api/public/events/${slug}`).then((r) => r.data),
}

/** Build the shareable public URL for a slug, using the current site origin. */
export function publicUrl(slug) {
  if (!slug) return ''
  return `${window.location.origin}/e/${slug}`
}
