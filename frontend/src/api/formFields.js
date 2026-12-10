import api from './client'

export const formFieldsApi = {
  list: (eventId) =>
    api.get(`/api/events/${eventId}/form-fields`).then((r) => r.data),
  add: (eventId, field) =>
    api.post(`/api/events/${eventId}/form-fields`, field).then((r) => r.data),
  update: (eventId, fieldId, field) =>
    api.put(`/api/events/${eventId}/form-fields/${fieldId}`, field).then((r) => r.data),
  remove: (eventId, fieldId) =>
    api.delete(`/api/events/${eventId}/form-fields/${fieldId}`).then((r) => r.data),
  reorder: (eventId, fieldIds) =>
    api.put(`/api/events/${eventId}/form-fields/reorder`, { fieldIds }).then((r) => r.data),
}

// The field types the builder offers, with friendly labels and flags that drive
// the editor (which inputs to show) and the renderer (how to render the field).
export const FIELD_TYPES = [
  { type: 'SHORT_TEXT', label: 'Short text', hasOptions: false, numeric: false },
  { type: 'LONG_TEXT', label: 'Long text (paragraph)', hasOptions: false, numeric: false },
  { type: 'EMAIL', label: 'Email', hasOptions: false, numeric: false },
  { type: 'PHONE', label: 'Phone', hasOptions: false, numeric: false },
  { type: 'NUMBER', label: 'Number', hasOptions: false, numeric: true },
  { type: 'DROPDOWN', label: 'Dropdown (pick one)', hasOptions: true, numeric: false },
  { type: 'RADIO', label: 'Radio (pick one)', hasOptions: true, numeric: false },
  { type: 'CHECKBOX', label: 'Checkbox (pick many)', hasOptions: true, numeric: false },
  { type: 'DATE', label: 'Date', hasOptions: false, numeric: false },
  { type: 'FILE', label: 'File upload', hasOptions: false, numeric: false },
]

export const fieldMeta = (type) =>
  FIELD_TYPES.find((f) => f.type === type) || FIELD_TYPES[0]
