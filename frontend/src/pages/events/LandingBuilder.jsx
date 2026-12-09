import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { landingApi, SECTION_TYPES, FONT_OPTIONS } from '../../api/landing'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Badge, Button, Card, Label, PageLoader, Select, TextInput } from '../../components/ui'
import SectionEditor from '../../components/landing/SectionEditor'

export default function LandingBuilder() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [landing, setLanding] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  // appearance form
  const [appearance, setAppearance] = useState(null)
  const [savingAppearance, setSavingAppearance] = useState(false)

  const [expanded, setExpanded] = useState(null)
  const [savingSection, setSavingSection] = useState(null)
  const [addType, setAddType] = useState('ABOUT')

  useEffect(() => {
    Promise.all([eventsApi.get(id), landingApi.get(id)])
      .then(([ev, lp]) => {
        setEvent(ev)
        applyLanding(lp)
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  function applyLanding(lp) {
    setLanding(lp)
    setAppearance({
      template: lp.template,
      primaryColor: lp.primaryColor,
      secondaryColor: lp.secondaryColor,
      backgroundColor: lp.backgroundColor,
      textColor: lp.textColor,
      fontFamily: lp.fontFamily,
      heroHeading: lp.heroHeading || '',
      heroSubheading: lp.heroSubheading || '',
    })
  }

  function flash(msg) {
    setNotice(msg)
    setTimeout(() => setNotice(''), 2500)
  }

  async function saveAppearance() {
    setSavingAppearance(true)
    setError('')
    try {
      const lp = await landingApi.updateSettings(id, appearance)
      applyLanding(lp)
      flash('Appearance saved')
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setSavingAppearance(false)
    }
  }

  async function saveSection(sectionId, payload) {
    setSavingSection(sectionId)
    setError('')
    try {
      const section = landing.sections.find((s) => s.id === sectionId)
      const lp = await landingApi.updateSection(id, sectionId, { ...payload, sectionType: section.sectionType })
      applyLanding(lp)
      flash('Section saved')
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setSavingSection(null)
    }
  }

  async function toggleEnabled(section) {
    try {
      const lp = await landingApi.updateSection(id, section.id, {
        sectionType: section.sectionType,
        enabled: !section.enabled,
        content: section.content,
        title: section.title,
      })
      applyLanding(lp)
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function move(index, dir) {
    const ids = landing.sections.map((s) => s.id)
    const target = index + dir
    if (target < 0 || target >= ids.length) return
    ;[ids[index], ids[target]] = [ids[target], ids[index]]
    try {
      const lp = await landingApi.reorder(id, ids)
      applyLanding(lp)
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function addSection() {
    try {
      const lp = await landingApi.addSection(id, { sectionType: addType })
      applyLanding(lp)
      flash('Section added')
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function removeSection(section) {
    if (!window.confirm('Remove this section?')) return
    try {
      const lp = await landingApi.deleteSection(id, section.id)
      applyLanding(lp)
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  if (loading) return <PageLoader />
  if (error && !landing) return <Alert type="error">{error}</Alert>

  const colorFields = [
    ['primaryColor', 'Primary'],
    ['secondaryColor', 'Secondary'],
    ['backgroundColor', 'Background'],
    ['textColor', 'Text'],
  ]

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <Link to={`/events/${id}`} className="text-sm text-slate-500 hover:text-slate-700">← Back to event</Link>
          <h1 className="text-2xl font-bold text-slate-900 mt-1">Landing page builder</h1>
          <p className="text-slate-500">Design the public page for “{event?.name}”.</p>
        </div>
        <Link to={`/events/${id}/landing/preview`}>
          <Button variant="secondary" size="lg">👁 Preview</Button>
        </Link>
      </div>

      {error && <Alert type="error">{error}</Alert>}
      {notice && <Alert type="success">{notice}</Alert>}

      {/* Appearance */}
      <Card className="p-6 space-y-4">
        <h2 className="font-semibold text-slate-900">Appearance</h2>

        <div>
          <Label>Template</Label>
          <div className="grid grid-cols-2 gap-3 max-w-md">
            {['CLASSIC', 'MODERN'].map((t) => (
              <button key={t} type="button" onClick={() => setAppearance((a) => ({ ...a, template: t }))}
                className={`rounded-lg border-2 p-3 text-left transition ${appearance.template === t ? 'border-indigo-600 bg-indigo-50' : 'border-slate-200 hover:border-slate-300'}`}>
                <p className="font-medium">{t === 'CLASSIC' ? 'Classic' : 'Modern'}</p>
                <p className="text-xs text-slate-500">{t === 'CLASSIC' ? 'Centered, editorial' : 'Bold hero, left-aligned'}</p>
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          {colorFields.map(([key, label]) => (
            <div key={key}>
              <Label>{label}</Label>
              <div className="flex items-center gap-2">
                <input type="color" value={appearance[key] || '#000000'}
                  onChange={(e) => setAppearance((a) => ({ ...a, [key]: e.target.value }))}
                  className="h-10 w-12 rounded border border-slate-300 cursor-pointer" />
                <TextInput value={appearance[key] || ''} onChange={(e) => setAppearance((a) => ({ ...a, [key]: e.target.value }))} />
              </div>
            </div>
          ))}
        </div>

        <div className="grid sm:grid-cols-3 gap-4">
          <div>
            <Label>Font</Label>
            <Select value={appearance.fontFamily} onChange={(e) => setAppearance((a) => ({ ...a, fontFamily: e.target.value }))}>
              {FONT_OPTIONS.map((f) => <option key={f} value={f}>{f}</option>)}
            </Select>
          </div>
          <div className="sm:col-span-2">
            <Label>Hero heading</Label>
            <TextInput value={appearance.heroHeading} onChange={(e) => setAppearance((a) => ({ ...a, heroHeading: e.target.value }))} placeholder={event?.name} />
          </div>
        </div>
        <div>
          <Label>Hero subheading</Label>
          <TextInput value={appearance.heroSubheading} onChange={(e) => setAppearance((a) => ({ ...a, heroSubheading: e.target.value }))} placeholder="A short tagline" />
        </div>

        <div className="flex justify-end">
          <Button onClick={saveAppearance} loading={savingAppearance}>Save appearance</Button>
        </div>
      </Card>

      {/* Sections */}
      <Card className="p-6 space-y-4">
        <div className="flex items-center justify-between flex-wrap gap-3">
          <h2 className="font-semibold text-slate-900">Page sections</h2>
          <div className="flex items-center gap-2">
            <Select value={addType} onChange={(e) => setAddType(e.target.value)} className="w-56">
              {SECTION_TYPES.map((s) => <option key={s.type} value={s.type}>{s.label}</option>)}
            </Select>
            <Button variant="secondary" onClick={addSection}>+ Add</Button>
          </div>
        </div>

        <div className="space-y-3">
          {landing.sections.map((section, index) => (
            <div key={section.id} className="rounded-lg border border-slate-200">
              <div className="flex items-center justify-between gap-2 px-4 py-3">
                <button className="flex items-center gap-2 text-left flex-1" onClick={() => setExpanded(expanded === section.id ? null : section.id)}>
                  <span className="text-slate-400">{expanded === section.id ? '▾' : '▸'}</span>
                  <span className="font-medium text-slate-800">{section.title || section.sectionType}</span>
                  {!section.enabled && <Badge color="slate">Hidden</Badge>}
                </button>
                <div className="flex items-center gap-1">
                  <button title="Move up" onClick={() => move(index, -1)} disabled={index === 0}
                    className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↑</button>
                  <button title="Move down" onClick={() => move(index, 1)} disabled={index === landing.sections.length - 1}
                    className="px-2 py-1 text-slate-500 hover:text-slate-800 disabled:opacity-30">↓</button>
                  <button title={section.enabled ? 'Hide' : 'Show'} onClick={() => toggleEnabled(section)}
                    className="px-2 py-1 text-slate-500 hover:text-indigo-700">{section.enabled ? '🙈' : '👁'}</button>
                  <button title="Delete" onClick={() => removeSection(section)}
                    className="px-2 py-1 text-slate-500 hover:text-red-600">🗑</button>
                </div>
              </div>
              {expanded === section.id && (
                <div className="border-t border-slate-100 p-4">
                  <SectionEditor
                    section={section}
                    saving={savingSection === section.id}
                    uploadImage={(file) => landingApi.uploadImage(id, file)}
                    onSave={(payload) => saveSection(section.id, payload)}
                  />
                </div>
              )}
            </div>
          ))}
        </div>
      </Card>
    </div>
  )
}
