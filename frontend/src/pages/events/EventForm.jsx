import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Button, Card, Label, PageLoader, Select, TextInput, Textarea } from '../../components/ui'

const EMPTY = {
  name: '', description: '', category: '', eventDate: '', startTime: '', endTime: '',
  mode: 'OFFLINE', venue: '', onlineUrl: '',
  organizerName: '', organizerEmail: '', organizerPhone: '',
  contactEmail: '', contactPhone: '', promoVideoUrl: '',
  registrationStart: '', registrationEnd: '', maxRegistrations: '',
}

export default function EventForm() {
  const { id } = useParams()
  const isEdit = Boolean(id)
  const navigate = useNavigate()

  const [form, setForm] = useState(EMPTY)
  const [banner, setBanner] = useState(null)
  const [logo, setLogo] = useState(null)
  const [existing, setExisting] = useState(null)
  const [loading, setLoading] = useState(isEdit)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!isEdit) return
    eventsApi
      .get(id)
      .then((ev) => {
        setExisting(ev)
        setForm({
          name: ev.name || '', description: ev.description || '', category: ev.category || '',
          eventDate: ev.eventDate || '', startTime: ev.startTime?.slice(0, 5) || '',
          endTime: ev.endTime?.slice(0, 5) || '', mode: ev.mode || 'OFFLINE',
          venue: ev.venue || '', onlineUrl: ev.onlineUrl || '',
          organizerName: ev.organizerName || '', organizerEmail: ev.organizerEmail || '',
          organizerPhone: ev.organizerPhone || '', contactEmail: ev.contactEmail || '',
          contactPhone: ev.contactPhone || '', promoVideoUrl: ev.promoVideoUrl || '',
          registrationStart: ev.registrationStart || '', registrationEnd: ev.registrationEnd || '',
          maxRegistrations: ev.maxRegistrations ?? '',
        })
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id, isEdit])

  const set = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }))

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSaving(true)
    try {
      // Nulls out empty strings so optional fields stay clean in the DB.
      const payload = Object.fromEntries(
        Object.entries(form).map(([k, v]) => [k, v === '' ? null : v]),
      )
      payload.name = form.name
      payload.mode = form.mode
      payload.maxRegistrations = form.maxRegistrations === '' ? null : Number(form.maxRegistrations)

      const saved = isEdit
        ? await eventsApi.update(id, payload)
        : await eventsApi.create(payload)

      if (banner) await eventsApi.uploadBanner(saved.id, banner)
      if (logo) await eventsApi.uploadLogo(saved.id, logo)

      navigate(`/events/${saved.id}`)
    } catch (err) {
      setError(errorMessage(err, 'Could not save the event'))
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <PageLoader />

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <button onClick={() => navigate(-1)} className="text-sm text-slate-500 hover:text-slate-700 mb-2">
          ← Back
        </button>
        <h1 className="text-2xl font-bold text-slate-900">
          {isEdit ? 'Edit event' : 'Create a new event'}
        </h1>
      </div>

      <form onSubmit={handleSubmit} className="space-y-6">
        <Alert type="error">{error}</Alert>

        {/* Basic details */}
        <Card className="p-6 space-y-4">
          <h2 className="font-semibold text-slate-900">Basic details</h2>
          <div>
            <Label htmlFor="name" required>Event name</Label>
            <TextInput id="name" value={form.name} onChange={set('name')} placeholder="TechFest 2027" required />
          </div>
          <div className="grid sm:grid-cols-2 gap-4">
            <div>
              <Label htmlFor="category">Category</Label>
              <TextInput id="category" value={form.category} onChange={set('category')} placeholder="Conference, Workshop…" />
            </div>
            <div>
              <Label htmlFor="mode">Mode</Label>
              <Select id="mode" value={form.mode} onChange={set('mode')}>
                <option value="OFFLINE">Offline (in person)</option>
                <option value="ONLINE">Online</option>
              </Select>
            </div>
          </div>
          <div>
            <Label htmlFor="description">Description</Label>
            <Textarea id="description" rows={5} value={form.description} onChange={set('description')} placeholder="What is this event about?" />
          </div>
        </Card>

        {/* Date & location */}
        <Card className="p-6 space-y-4">
          <h2 className="font-semibold text-slate-900">Date & location</h2>
          <div className="grid sm:grid-cols-3 gap-4">
            <div>
              <Label htmlFor="eventDate">Date</Label>
              <TextInput id="eventDate" type="date" value={form.eventDate} onChange={set('eventDate')} />
            </div>
            <div>
              <Label htmlFor="startTime">Start time</Label>
              <TextInput id="startTime" type="time" value={form.startTime} onChange={set('startTime')} />
            </div>
            <div>
              <Label htmlFor="endTime">End time</Label>
              <TextInput id="endTime" type="time" value={form.endTime} onChange={set('endTime')} />
            </div>
          </div>
          {form.mode === 'OFFLINE' ? (
            <div>
              <Label htmlFor="venue">Venue / location</Label>
              <TextInput id="venue" value={form.venue} onChange={set('venue')} placeholder="Main Auditorium, City" />
            </div>
          ) : (
            <div>
              <Label htmlFor="onlineUrl">Online link</Label>
              <TextInput id="onlineUrl" value={form.onlineUrl} onChange={set('onlineUrl')} placeholder="https://meet.example.com/…" />
            </div>
          )}
        </Card>

        {/* Registration window & capacity (Module 6) */}
        <Card className="p-6 space-y-4">
          <h2 className="font-semibold text-slate-900">Registration window & capacity</h2>
          <p className="text-sm text-slate-500">
            Optional. Leave blank for registrations to open as soon as the event is published,
            with no end date or overall cap. Per-ticket limits are set on the Tickets tab.
          </p>
          <div className="grid sm:grid-cols-3 gap-4">
            <div>
              <Label htmlFor="registrationStart">Registration opens</Label>
              <TextInput id="registrationStart" type="date" value={form.registrationStart} onChange={set('registrationStart')} />
            </div>
            <div>
              <Label htmlFor="registrationEnd">Registration closes</Label>
              <TextInput id="registrationEnd" type="date" value={form.registrationEnd} onChange={set('registrationEnd')} />
            </div>
            <div>
              <Label htmlFor="maxRegistrations">Max registrations</Label>
              <TextInput id="maxRegistrations" type="number" min="1" value={form.maxRegistrations} onChange={set('maxRegistrations')} placeholder="No limit" />
            </div>
          </div>
        </Card>

        {/* Organizer & contact */}
        <Card className="p-6 space-y-4">
          <h2 className="font-semibold text-slate-900">Organizer & contact</h2>
          <div className="grid sm:grid-cols-3 gap-4">
            <div>
              <Label htmlFor="organizerName">Organizer name</Label>
              <TextInput id="organizerName" value={form.organizerName} onChange={set('organizerName')} />
            </div>
            <div>
              <Label htmlFor="organizerEmail">Organizer email</Label>
              <TextInput id="organizerEmail" type="email" value={form.organizerEmail} onChange={set('organizerEmail')} />
            </div>
            <div>
              <Label htmlFor="organizerPhone">Organizer phone</Label>
              <TextInput id="organizerPhone" value={form.organizerPhone} onChange={set('organizerPhone')} />
            </div>
          </div>
          <div className="grid sm:grid-cols-2 gap-4">
            <div>
              <Label htmlFor="contactEmail">Contact email</Label>
              <TextInput id="contactEmail" type="email" value={form.contactEmail} onChange={set('contactEmail')} />
            </div>
            <div>
              <Label htmlFor="contactPhone">Contact phone</Label>
              <TextInput id="contactPhone" value={form.contactPhone} onChange={set('contactPhone')} />
            </div>
          </div>
        </Card>

        {/* Media */}
        <Card className="p-6 space-y-4">
          <h2 className="font-semibold text-slate-900">Media</h2>
          <div className="grid sm:grid-cols-2 gap-4">
            <div>
              <Label htmlFor="banner">Banner</Label>
              {existing?.bannerUrl && !banner && (
                <img src={existing.bannerUrl} alt="" className="mb-2 h-20 w-full object-cover rounded-lg border" />
              )}
              <input id="banner" type="file" accept="image/*" onChange={(e) => setBanner(e.target.files?.[0] || null)}
                className="block w-full text-sm text-slate-500 file:mr-3 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100" />
            </div>
            <div>
              <Label htmlFor="logo">Event logo</Label>
              {existing?.logoUrl && !logo && (
                <img src={existing.logoUrl} alt="" className="mb-2 h-20 w-20 object-cover rounded-lg border" />
              )}
              <input id="logo" type="file" accept="image/*" onChange={(e) => setLogo(e.target.files?.[0] || null)}
                className="block w-full text-sm text-slate-500 file:mr-3 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100" />
            </div>
          </div>
          <div>
            <Label htmlFor="promoVideoUrl">Promotional video link</Label>
            <TextInput id="promoVideoUrl" value={form.promoVideoUrl} onChange={set('promoVideoUrl')} placeholder="https://youtube.com/…" />
          </div>
        </Card>

        <div className="flex items-center justify-end gap-3">
          <Button variant="secondary" type="button" onClick={() => navigate(-1)}>Cancel</Button>
          <Button type="submit" loading={saving} size="lg">
            {isEdit ? 'Save changes' : 'Create event'}
          </Button>
        </div>
      </form>
    </div>
  )
}
