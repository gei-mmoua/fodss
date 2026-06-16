import React, { useEffect, useState } from 'react'

const APP = import.meta.env.VITE_APP_NAME || 'fodss'

export default function MapConfigEditor() {
  const [text, setText] = useState('')
  const [msg, setMsg] = useState('')

  useEffect(() => { load() }, [])

  async function load() {
    const res = await fetch(`/service/maps/${APP}/config`)
    if (res.ok) { const t = await res.text(); setText(t) }
  }

  async function save() {
    const res = await fetch(`/service/maps/${APP}/config`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: text, credentials: 'include' })
    if (res.ok) setMsg('Saved')
    else setMsg('Save failed')
  }

  return (
    <div style={{ marginTop: 12 }}>
      <h3>Map Config Editor</h3>
      <textarea value={text} onChange={e => setText(e.target.value)} style={{ width: '100%', height: 200 }} />
      <div>
        <button onClick={save}>Save Config</button>
        <span>{msg}</span>
      </div>
    </div>
  )
}
