import { useState } from 'react'
import { FIELD_TYPES, fieldMeta } from '../../api/formFields'
import { Button, Label, Select, TextInput, Textarea } from '../ui'

/**
 * Edits one registration-form field. Shows only the inputs relevant to the chosen
 * type: options for choice types, length limits for text, numeric range for NUMBER.
 * Converts the options textarea (one per line) into the JSON array the API expects.
 */
export default function FieldEditor({ field, saving, onSave }) {
  const [draft, setDraft] = useState(() => ({
    label: field.label || '',
    fieldType: field.fieldType || 'SHORT_TEXT',
    required: !!field.required,
    placeholder: field.placeholder || '',
    helpText: field.helpText || '',
    optionsText: Array.isArray(field.options) ? field.options.join('\n') : '',
    minLength: field.minLength ?? '',
    maxLength: field.maxLength ?? '',
    minValue: field.minValue ?? '',
    maxValue: field.maxValue ?? '',
  }))

  const meta = fieldMeta(draft.fieldType)
  const set = (patch) => setDraft((d) => ({ ...d, ...patch }))

  function save() {
    const options = meta.hasOptions
      ? draft.optionsText.split('\n').map((s) => s.trim()).filter(Boolean)
      : null
    const num = (v) => (v === '' || v == null ? null : Number(v))
    const textType = draft.fieldType === 'SHORT_TEXT' || draft.fieldType === 'LONG_TEXT'
    onSave({
      label: draft.label.trim(),
      fieldType: draft.fieldType,
      required: draft.required,
      placeholder: draft.placeholder || null,
      helpText: draft.helpText || null,
      options,
      minLength: textType ? num(draft.minLength) : null,
      maxLength: textType ? num(draft.maxLength) : null,
      minValue: meta.numeric ? num(draft.minValue) : null,
      maxValue: meta.numeric ? num(draft.maxValue) : null,
    })
  }

  const textType = draft.fieldType === 'SHORT_TEXT' || draft.fieldType === 'LONG_TEXT'

  return (
    <div className="space-y-4">
      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <Label required>Label</Label>
          <TextInput value={draft.label} onChange={(e) => set({ label: e.target.value })}
            placeholder="e.g. College name" />
        </div>
        <div>
          <Label>Field type</Label>
          <Select value={draft.fieldType} onChange={(e) => set({ fieldType: e.target.value })}>
            {FIELD_TYPES.map((t) => <option key={t.type} value={t.type}>{t.label}</option>)}
          </Select>
        </div>
      </div>

      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <Label>Placeholder</Label>
          <TextInput value={draft.placeholder} onChange={(e) => set({ placeholder: e.target.value })} />
        </div>
        <div>
          <Label>Help text</Label>
          <TextInput value={draft.helpText} onChange={(e) => set({ helpText: e.target.value })} />
        </div>
      </div>

      {meta.hasOptions && (
        <div>
          <Label required>Options (one per line)</Label>
          <Textarea rows={4} value={draft.optionsText}
            onChange={(e) => set({ optionsText: e.target.value })}
            placeholder={'Option 1\nOption 2\nOption 3'} />
        </div>
      )}

      {textType && (
        <div className="grid grid-cols-2 gap-4 max-w-sm">
          <div>
            <Label>Min length</Label>
            <TextInput type="number" min="0" value={draft.minLength}
              onChange={(e) => set({ minLength: e.target.value })} />
          </div>
          <div>
            <Label>Max length</Label>
            <TextInput type="number" min="0" value={draft.maxLength}
              onChange={(e) => set({ maxLength: e.target.value })} />
          </div>
        </div>
      )}

      {meta.numeric && (
        <div className="grid grid-cols-2 gap-4 max-w-sm">
          <div>
            <Label>Min value</Label>
            <TextInput type="number" value={draft.minValue}
              onChange={(e) => set({ minValue: e.target.value })} />
          </div>
          <div>
            <Label>Max value</Label>
            <TextInput type="number" value={draft.maxValue}
              onChange={(e) => set({ maxValue: e.target.value })} />
          </div>
        </div>
      )}

      <label className="flex items-center gap-2 text-sm text-slate-700">
        <input type="checkbox" checked={draft.required}
          onChange={(e) => set({ required: e.target.checked })} />
        Required field
      </label>

      <div className="flex justify-end">
        <Button onClick={save} loading={saving} disabled={!draft.label.trim()}>Save field</Button>
      </div>
    </div>
  )
}
