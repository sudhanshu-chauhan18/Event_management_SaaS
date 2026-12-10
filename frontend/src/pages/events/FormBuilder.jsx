import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { formFieldsApi, fieldMeta } from '../../api/formFields'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Badge, Button, Card, PageLoader } from '../../components/ui'
import FieldEditor from '../../components/form/FieldEditor'
import FormRenderer from '../../components/form/FormRenderer'

/**
 * Module 5 — the registration form builder. Organizers add/remove fields, mark
 * each required/optional, set options for choice fields and validation rules, and
 * reorder them. A live preview on the right shows exactly the form participants
 * will fill on the public landing page.
 */
export default function FormBuilder() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [fields, setFields] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [expanded, setExpanded] = useState(null) // field id being edited, or 'new'
  const [saving, setSaving] = useState(null)

  useEffect(() => {
    Promise.all([eventsApi.get(id), formFieldsApi.list(id)])
      .then(([ev, fs]) => {
        setEvent(ev)
        setFields(fs)
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  function flash(msg) {
    setNotice(msg)
    setTimeout(() => setNotice(''), 2500)
  }

  async function saveField(fieldId, payload) {
    setSaving(fieldId)
    setError('')
    try {
      if (fieldId === 'new') {
        await formFieldsApi.add(id, payload)
        flash('Field added')
      } else {
        await formFieldsApi.update(id, fieldId, payload)
        flash('Field saved')
      }
      setFields(await formFieldsApi.list(id))
      setExpanded(null)
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setSaving(null)
    }
  }

  async function removeField(field) {
    if (!window.confirm(`Remove “${field.label}”?`)) return
    setError('')
    try {
      await formFieldsApi.remove(id, field.id)
      setFields(await formFieldsApi.list(id))
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function move(index, dir) {
    const ids = fields.map((f) => f.id)
    const target = index + dir
    if (target < 0 || target >= ids.length) return
    ;[ids[index], ids[target]] = [ids[target], ids[index]]
    try {
      setFields(await formFieldsApi.reorder(id, ids))
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  if (loading) return <PageLoader />
  if (error && !fields.length && !event) return <Alert type="error">{error}</Alert>

  const blankField = { label: '', fieldType: 'SHORT_TEXT', required: false }

  return (
    <div className="space-y-6">
      <div>
        <Link to={`/events/${id}`} className="text-sm text-slate-500 hover:text-slate-700">← Back to event</Link>
        <h1 className="text-2xl font-bold text-slate-900 mt-1">Registration form builder</h1>
        <p className="text-slate-500">Choose what to collect from people registering for “{event?.name}”.</p>
      </div>

      {error && <Alert type="error">{error}</Alert>}
      {notice && <Alert type="success">{notice}</Alert>}

      <div className="grid lg:grid-cols-5 gap-6 items-start">
        {/* Builder */}
        <Card className="p-6 space-y-4 lg:col-span-3">
          <div className="flex items-center justify-between">
            <h2 className="font-semibold text-slate-900">Fields</h2>
            <Button variant="secondary" onClick={() => setExpanded(expanded === 'new' ? null : 'new')}>
              {expanded === 'new' ? 'Cancel' : '+ Add field'}
            </Button>
          </div>

          {expanded === 'new' && (
            <div className="rounded-lg border border-indigo-200 bg-indigo-50/40 p-4">
              <FieldEditor field={blankField} saving={saving === 'new'}
                onSave={(payload) => saveField('new', payload)} />
            </div>
          )}

          <div className="space-y-3">
            {fields.map((field, index) => (
              <div key={field.id} className="rounded-lg border border-slate-200">
                <div className="flex items-center justify-between gap-2 px-4 py-3">
                  <button className="flex items-center gap-2 text-left flex-1"
                    onClick={() => setExpanded(expanded === field.id ? null : field.id)}>
                    <span className="text-slate-400">{expanded === field.id ? '▾' : '▸'}</span>
                    <span className="font-medium text-slate-800">{field.label}</span>
                    <Badge color="slate">{fieldMeta(field.fieldType).label}</Badge>
                    {field.required && <Badge color="indigo">Required</Badge>}
                  </button>
                  <div className="flex items-center gap-1">
                    <button title="Move up" onClick={() => move(index, -1)} disabled={index === 0}
                      className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↑</button>
                    <button title="Move down" onClick={() => move(index, 1)} disabled={index === fields.length - 1}
                      className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↓</button>
                    <button title="Delete" onClick={() => removeField(field)}
                      className="px-2 py-1 text-slate-500 hover:text-red-600">🗑</button>
                  </div>
                </div>
                {expanded === field.id && (
                  <div className="border-t border-slate-100 p-4">
                    <FieldEditor field={field} saving={saving === field.id}
                      onSave={(payload) => saveField(field.id, payload)} />
                  </div>
                )}
              </div>
            ))}
            {!fields.length && (
              <p className="text-sm text-slate-500">No fields yet — add your first field above.</p>
            )}
          </div>
        </Card>

        {/* Live preview */}
        <Card className="p-6 lg:col-span-2 lg:sticky lg:top-20">
          <h2 className="font-semibold text-slate-900 mb-1">Live preview</h2>
          <p className="text-xs text-slate-500 mb-4">This is the form people will see on your public page.</p>
          <FormRenderer fields={fields} />
        </Card>
      </div>
    </div>
  )
}
