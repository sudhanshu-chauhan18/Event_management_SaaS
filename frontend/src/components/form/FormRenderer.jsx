import { useMemo, useState } from 'react'

/**
 * Renders a live registration form from the builder's field definitions and runs
 * the same validation rules on the client (required, email/phone format, and the
 * optional min/max length and number-range rules). Presentational and reusable:
 * the in-app Preview uses it now, and the public registration page (Phase 8) will
 * reuse it by passing an `onSubmit` that posts to the public endpoint.
 *
 * With no `onSubmit`, it behaves as a non-submitting preview.
 */
export default function FormRenderer({
  fields = [], theme = {}, onSubmit, submitLabel = 'Register',
  beforeFields = null, disabled = false, suppressDoneScreen = false,
}) {
  const primary = theme.primary || '#4f46e5'
  const initial = useMemo(() => {
    const v = {}
    for (const f of fields) v[f.id] = f.fieldType === 'CHECKBOX' ? [] : ''
    return v
  }, [fields])

  const [values, setValues] = useState(initial)
  const [errors, setErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)
  const [done, setDone] = useState(false)
  const [formError, setFormError] = useState('')

  function setValue(id, value) {
    setValues((v) => ({ ...v, [id]: value }))
  }

  function toggleCheckbox(id, option) {
    setValues((v) => {
      const cur = Array.isArray(v[id]) ? v[id] : []
      return { ...v, [id]: cur.includes(option) ? cur.filter((o) => o !== option) : [...cur, option] }
    })
  }

  function validate() {
    const errs = {}
    for (const f of fields) {
      const val = values[f.id]
      const isEmpty = f.fieldType === 'CHECKBOX' ? !val || val.length === 0 : !val
      if (f.required && isEmpty) {
        errs[f.id] = 'This field is required'
        continue
      }
      if (isEmpty) continue // optional & blank → nothing else to check

      if (f.fieldType === 'EMAIL' && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) {
        errs[f.id] = 'Enter a valid email address'
      } else if (f.fieldType === 'PHONE' && !/^[+]?[\d\s()-]{7,20}$/.test(val)) {
        errs[f.id] = 'Enter a valid phone number'
      } else if (f.fieldType === 'NUMBER') {
        const n = Number(val)
        if (Number.isNaN(n)) errs[f.id] = 'Enter a number'
        else if (f.minValue != null && n < f.minValue) errs[f.id] = `Must be at least ${f.minValue}`
        else if (f.maxValue != null && n > f.maxValue) errs[f.id] = `Must be at most ${f.maxValue}`
      } else if (f.fieldType === 'SHORT_TEXT' || f.fieldType === 'LONG_TEXT') {
        if (f.minLength != null && val.length < f.minLength) errs[f.id] = `At least ${f.minLength} characters`
        else if (f.maxLength != null && val.length > f.maxLength) errs[f.id] = `At most ${f.maxLength} characters`
      }
    }
    setErrors(errs)
    return Object.keys(errs).length === 0
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setFormError('')
    if (!validate()) return
    if (!onSubmit) {
      setDone(true) // preview mode: acknowledge without hitting the server
      return
    }
    setSubmitting(true)
    try {
      await onSubmit(values)
      if (!suppressDoneScreen) setDone(true)
    } catch (err) {
      // onSubmit signals a submit-time problem (e.g. no ticket chosen, server rejection)
      setFormError(err?.message || 'Could not submit. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  if (!fields.length) {
    return <p className="text-sm text-slate-500">No form fields have been added yet.</p>
  }

  if (done && !suppressDoneScreen) {
    return (
      <div className="text-center py-6">
        <div className="text-3xl mb-2">✅</div>
        <p className="font-semibold text-slate-800">Thanks — your registration was received.</p>
        {!onSubmit && <p className="text-xs text-slate-500 mt-1">(Preview only — not actually submitted.)</p>}
      </div>
    )
  }

  const fieldClass =
    'w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2'

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      {beforeFields}
      {fields.map((f) => (
        <div key={f.id}>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            {f.label} {f.required && <span className="text-red-500">*</span>}
          </label>

          {f.fieldType === 'LONG_TEXT' ? (
            <textarea rows={4} className={fieldClass} placeholder={f.placeholder || ''}
              style={{ '--tw-ring-color': primary }}
              value={values[f.id]} onChange={(e) => setValue(f.id, e.target.value)} />
          ) : f.fieldType === 'DROPDOWN' ? (
            <select className={fieldClass} style={{ '--tw-ring-color': primary }}
              value={values[f.id]} onChange={(e) => setValue(f.id, e.target.value)}>
              <option value="">Select…</option>
              {optionList(f).map((o) => <option key={o} value={o}>{o}</option>)}
            </select>
          ) : f.fieldType === 'RADIO' ? (
            <div className="space-y-1.5">
              {optionList(f).map((o) => (
                <label key={o} className="flex items-center gap-2 text-sm text-slate-700">
                  <input type="radio" name={`f-${f.id}`} value={o}
                    checked={values[f.id] === o} onChange={() => setValue(f.id, o)} />
                  {o}
                </label>
              ))}
            </div>
          ) : f.fieldType === 'CHECKBOX' ? (
            <div className="space-y-1.5">
              {optionList(f).map((o) => (
                <label key={o} className="flex items-center gap-2 text-sm text-slate-700">
                  <input type="checkbox" value={o}
                    checked={(values[f.id] || []).includes(o)} onChange={() => toggleCheckbox(f.id, o)} />
                  {o}
                </label>
              ))}
            </div>
          ) : f.fieldType === 'FILE' ? (
            <input type="file" className="block w-full text-sm text-slate-600"
              onChange={(e) => setValue(f.id, e.target.files?.[0]?.name || '')} />
          ) : (
            <input
              type={f.fieldType === 'NUMBER' ? 'number' : f.fieldType === 'DATE' ? 'date'
                : f.fieldType === 'EMAIL' ? 'email' : f.fieldType === 'PHONE' ? 'tel' : 'text'}
              className={fieldClass} style={{ '--tw-ring-color': primary }}
              placeholder={f.placeholder || ''}
              value={values[f.id]} onChange={(e) => setValue(f.id, e.target.value)} />
          )}

          {f.helpText && <p className="mt-1 text-xs text-slate-500">{f.helpText}</p>}
          {errors[f.id] && <p className="mt-1 text-xs text-red-600">{errors[f.id]}</p>}
        </div>
      ))}

      {formError && (
        <p className="rounded-lg bg-red-50 border border-red-200 px-3 py-2 text-sm text-red-700">{formError}</p>
      )}

      <button type="submit" disabled={submitting || disabled}
        className="w-full rounded-lg px-4 py-2.5 text-sm font-semibold text-white transition disabled:opacity-60"
        style={{ backgroundColor: primary }}>
        {submitting ? 'Submitting…' : submitLabel}
      </button>
    </form>
  )
}

function optionList(field) {
  const o = field.options
  if (Array.isArray(o)) return o
  return []
}
