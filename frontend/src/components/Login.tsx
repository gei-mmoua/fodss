import React, { useState } from 'react'

export default function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    const res = await fetch('/service/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
      credentials: 'include'
    })
    if (res.ok) setMessage('Logged in')
    else {
      const body = await res.json().catch(() => null)
      setMessage((body && body.message) || 'Login failed')
    }
  }

  async function requestReset() {
    const res = await fetch('/service/auth/request-password-reset', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email: username })
    })
    const json = await res.json().catch(() => null)
    setMessage('Reset token (dev): ' + (json?.resetToken || 'n/a'))
  }

  return (
    <div style={{ marginBottom: 12 }}>
      <form onSubmit={submit}>
        <input placeholder="email" value={username} onChange={e => setUsername(e.target.value)} />
        <input placeholder="password" type="password" value={password} onChange={e => setPassword(e.target.value)} />
        <button type="submit">Login</button>
        <button type="button" onClick={requestReset}>Request Reset</button>
      </form>
      <div>{message}</div>
    </div>
  )
}
