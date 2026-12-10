import { useState } from 'react'
import { Button, Label, TextInput, Textarea } from '../ui'

/**
 * Edits one ticket category. Price blank/0 = free; capacity blank = unlimited.
 * The "Free" toggle is a convenience that just zeroes the price field.
 */
export default function TicketEditor({ ticket, saving, onSave }) {
  const [draft, setDraft] = useState(() => ({
    name: ticket.name || '',
    description: ticket.description || '',
    price: ticket.price != null && Number(ticket.price) ? String(ticket.price) : '',
    capacity: ticket.capacity ?? '',
    active: ticket.active ?? true,
  }))

  const set = (patch) => setDraft((d) => ({ ...d, ...patch }))

  function save() {
    onSave({
      name: draft.name.trim(),
      description: draft.description || null,
      price: draft.price === '' ? 0 : Number(draft.price),
      capacity: draft.capacity === '' ? null : Number(draft.capacity),
      active: draft.active,
    })
  }

  return (
    <div className="space-y-4">
      <div>
        <Label required>Name</Label>
        <TextInput value={draft.name} onChange={(e) => set({ name: e.target.value })}
          placeholder="e.g. General, VIP, Early Bird" />
      </div>

      <div>
        <Label>Description</Label>
        <Textarea rows={2} value={draft.description}
          onChange={(e) => set({ description: e.target.value })}
          placeholder="What this ticket includes (optional)" />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <Label>Price (₹)</Label>
          <TextInput type="number" min="0" step="0.01" value={draft.price}
            onChange={(e) => set({ price: e.target.value })}
            placeholder="0 = free" disabled={draft.price === '' && false} />
          <label className="mt-1 flex items-center gap-2 text-xs text-slate-600">
            <input type="checkbox" checked={draft.price === '' || Number(draft.price) === 0}
              onChange={(e) => set({ price: e.target.checked ? '' : '100' })} />
            Free ticket
          </label>
        </div>
        <div>
          <Label>Capacity</Label>
          <TextInput type="number" min="1" value={draft.capacity}
            onChange={(e) => set({ capacity: e.target.value })}
            placeholder="blank = unlimited" />
          <p className="mt-1 text-xs text-slate-500">Leave blank for no limit.</p>
        </div>
      </div>

      <label className="flex items-center gap-2 text-sm text-slate-700">
        <input type="checkbox" checked={draft.active}
          onChange={(e) => set({ active: e.target.checked })} />
        Active (available for registration)
      </label>

      <div className="flex justify-end">
        <Button onClick={save} loading={saving} disabled={!draft.name.trim()}>Save ticket</Button>
      </div>
    </div>
  )
}
