import api from './client'

export const landingApi = {
  get: (eventId) => api.get(`/api/events/${eventId}/landing`).then((r) => r.data),
  updateSettings: (eventId, settings) =>
    api.put(`/api/events/${eventId}/landing/settings`, settings).then((r) => r.data),
  addSection: (eventId, section) =>
    api.post(`/api/events/${eventId}/landing/sections`, section).then((r) => r.data),
  updateSection: (eventId, sectionId, section) =>
    api.put(`/api/events/${eventId}/landing/sections/${sectionId}`, section).then((r) => r.data),
  deleteSection: (eventId, sectionId) =>
    api.delete(`/api/events/${eventId}/landing/sections/${sectionId}`).then((r) => r.data),
  reorder: (eventId, sectionIds) =>
    api.put(`/api/events/${eventId}/landing/sections/reorder`, { sectionIds }).then((r) => r.data),
  uploadImage: (eventId, file) => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post(`/api/events/${eventId}/landing/images`, fd).then((r) => r.data.url)
  },
}

// Section types that can be added, with friendly labels.
export const SECTION_TYPES = [
  { type: 'ABOUT', label: 'About the Event' },
  { type: 'HIGHLIGHTS', label: 'Highlights' },
  { type: 'SCHEDULE', label: 'Event Schedule' },
  { type: 'SPEAKERS', label: 'Speakers / Guests' },
  { type: 'SPONSORS', label: 'Sponsors' },
  { type: 'GALLERY', label: 'Image Gallery' },
  { type: 'VENUE', label: 'Venue Details' },
  { type: 'FAQS', label: 'FAQs' },
  { type: 'CONTACT', label: 'Contact Information' },
]

// Font choices offered in the builder.
export const FONT_OPTIONS = [
  'Inter',
  'Georgia',
  'Poppins',
  'Roboto',
  'Merriweather',
  'system-ui',
]
