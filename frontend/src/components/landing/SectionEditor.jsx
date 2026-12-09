import { useState } from 'react'
import { Button, Label, Select, TextInput, Textarea } from '../ui'

/** A small image-upload button that returns the stored URL via onUploaded. */
function ImageUpload({ onUpload, current, label = 'Upload image' }) {
  const [busy, setBusy] = useState(false)
  async function handle(e) {
    const file = e.target.files?.[0]
    if (!file) return
    setBusy(true)
    try {
      const url = await onUpload(file)
      current?.set(url)
    } finally {
      setBusy(false)
      e.target.value = ''
    }
  }
  return (
    <label className="inline-flex items-center gap-2 text-xs text-indigo-700 cursor-pointer">
      <span className="px-2 py-1 rounded bg-indigo-50 hover:bg-indigo-100">{busy ? 'Uploading…' : label}</span>
      <input type="file" accept="image/*" className="hidden" onChange={handle} />
    </label>
  )
}

/** Generic list editor: add/remove rows, each row rendered by `renderRow`. */
function Repeater({ items, onChange, blank, renderRow, addLabel = 'Add item' }) {
  function update(i, next) {
    const copy = [...items]
    copy[i] = next
    onChange(copy)
  }
  function remove(i) {
    onChange(items.filter((_, idx) => idx !== i))
  }
  return (
    <div className="space-y-3">
      {items.map((item, i) => (
        <div key={i} className="relative rounded-lg border border-slate-200 p-3 pr-9">
          {renderRow(item, (next) => update(i, next))}
          <button type="button" onClick={() => remove(i)}
                  className="absolute top-2 right-2 text-slate-400 hover:text-red-600 text-sm">✕</button>
        </div>
      ))}
      <Button type="button" variant="secondary" size="sm" onClick={() => onChange([...items, { ...blank }])}>
        + {addLabel}
      </Button>
    </div>
  )
}

/**
 * Editor for a single landing section. Holds a local editable copy of the title
 * + content; "Save section" persists via onSave. The body switches on the
 * section type.
 */
export default function SectionEditor({ section, uploadImage, onSave, saving }) {
  const [title, setTitle] = useState(section.title || '')
  const [content, setContent] = useState(section.content || {})

  const set = (key, value) => setContent((c) => ({ ...c, [key]: value }))

  function body() {
    switch (section.sectionType) {
      case 'ABOUT':
        return (
          <Textarea rows={5} value={content.body || ''} onChange={(e) => set('body', e.target.value)}
                    placeholder="Describe your event…" />
        )
      case 'HIGHLIGHTS':
        return (
          <Repeater items={content.items || []} onChange={(items) => set('items', items)}
                    blank="" addLabel="highlight"
                    renderRow={(item, update) => (
                      <TextInput value={item} onChange={(e) => update(e.target.value)} placeholder="e.g. 20+ speakers" />
                    )} />
        )
      case 'SCHEDULE':
        return (
          <Repeater items={content.items || []} onChange={(items) => set('items', items)}
                    blank={{ time: '', title: '', description: '' }} addLabel="agenda item"
                    renderRow={(item, update) => (
                      <div className="grid gap-2">
                        <div className="grid grid-cols-3 gap-2">
                          <TextInput value={item.time} onChange={(e) => update({ ...item, time: e.target.value })} placeholder="10:00 AM" />
                          <TextInput className="col-span-2" value={item.title} onChange={(e) => update({ ...item, title: e.target.value })} placeholder="Session title" />
                        </div>
                        <TextInput value={item.description} onChange={(e) => update({ ...item, description: e.target.value })} placeholder="Short description (optional)" />
                      </div>
                    )} />
        )
      case 'SPEAKERS':
        return (
          <Repeater items={content.people || []} onChange={(people) => set('people', people)}
                    blank={{ name: '', role: '', photoUrl: '', bio: '' }} addLabel="speaker"
                    renderRow={(item, update) => (
                      <div className="grid gap-2">
                        <div className="grid grid-cols-2 gap-2">
                          <TextInput value={item.name} onChange={(e) => update({ ...item, name: e.target.value })} placeholder="Name" />
                          <TextInput value={item.role} onChange={(e) => update({ ...item, role: e.target.value })} placeholder="Role / title" />
                        </div>
                        <TextInput value={item.bio} onChange={(e) => update({ ...item, bio: e.target.value })} placeholder="Short bio (optional)" />
                        <div className="flex items-center gap-3">
                          {item.photoUrl && <img src={item.photoUrl} alt="" className="w-10 h-10 rounded-full object-cover" />}
                          <ImageUpload onUpload={uploadImage} label="Photo" current={{ set: (url) => update({ ...item, photoUrl: url }) }} />
                        </div>
                      </div>
                    )} />
        )
      case 'SPONSORS':
        return (
          <Repeater items={content.sponsors || []} onChange={(sponsors) => set('sponsors', sponsors)}
                    blank={{ name: '', logoUrl: '', url: '' }} addLabel="sponsor"
                    renderRow={(item, update) => (
                      <div className="grid gap-2">
                        <div className="grid grid-cols-2 gap-2">
                          <TextInput value={item.name} onChange={(e) => update({ ...item, name: e.target.value })} placeholder="Sponsor name" />
                          <TextInput value={item.url} onChange={(e) => update({ ...item, url: e.target.value })} placeholder="https://…" />
                        </div>
                        <div className="flex items-center gap-3">
                          {item.logoUrl && <img src={item.logoUrl} alt="" className="h-8 object-contain" />}
                          <ImageUpload onUpload={uploadImage} label="Logo" current={{ set: (url) => update({ ...item, logoUrl: url }) }} />
                        </div>
                      </div>
                    )} />
        )
      case 'GALLERY':
        return (
          <div className="space-y-3">
            <div className="grid grid-cols-3 gap-2">
              {(content.images || []).map((src, i) => (
                <div key={i} className="relative">
                  <img src={src} alt="" className="w-full h-24 object-cover rounded" />
                  <button type="button" onClick={() => set('images', content.images.filter((_, idx) => idx !== i))}
                          className="absolute top-1 right-1 bg-white/80 rounded px-1 text-red-600 text-xs">✕</button>
                </div>
              ))}
            </div>
            <ImageUpload onUpload={uploadImage} label="Add image"
                         current={{ set: (url) => set('images', [...(content.images || []), url]) }} />
          </div>
        )
      case 'VENUE':
        return (
          <div className="space-y-2">
            <TextInput value={content.address || ''} onChange={(e) => set('address', e.target.value)} placeholder="Address" />
            <TextInput value={content.mapUrl || ''} onChange={(e) => set('mapUrl', e.target.value)} placeholder="Google Maps link" />
            <TextInput value={content.note || ''} onChange={(e) => set('note', e.target.value)} placeholder="Directions / note" />
          </div>
        )
      case 'FAQS':
        return (
          <Repeater items={content.faqs || []} onChange={(faqs) => set('faqs', faqs)}
                    blank={{ q: '', a: '' }} addLabel="question"
                    renderRow={(item, update) => (
                      <div className="grid gap-2">
                        <TextInput value={item.q} onChange={(e) => update({ ...item, q: e.target.value })} placeholder="Question" />
                        <Textarea rows={2} value={item.a} onChange={(e) => update({ ...item, a: e.target.value })} placeholder="Answer" />
                      </div>
                    )} />
        )
      case 'CONTACT':
        return (
          <div className="space-y-2">
            <TextInput value={content.email || ''} onChange={(e) => set('email', e.target.value)} placeholder="Email" />
            <TextInput value={content.phone || ''} onChange={(e) => set('phone', e.target.value)} placeholder="Phone" />
            <TextInput value={content.website || ''} onChange={(e) => set('website', e.target.value)} placeholder="Website" />
            <TextInput value={content.note || ''} onChange={(e) => set('note', e.target.value)} placeholder="Note" />
          </div>
        )
      default:
        return null
    }
  }

  return (
    <div className="space-y-3">
      <div>
        <Label>Section heading</Label>
        <TextInput value={title} onChange={(e) => setTitle(e.target.value)} />
      </div>
      {body()}
      <div className="flex justify-end">
        <Button type="button" size="sm" loading={saving} onClick={() => onSave({ title, content })}>
          Save section
        </Button>
      </div>
    </div>
  )
}

export { Select }
