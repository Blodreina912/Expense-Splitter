import React, { useState } from 'react'
import { api } from '../api/client.js'

export default function Login({ onToken }) {
  const [isNew, setNew] = useState(false)
  const [error, setError] = useState('')

  async function submit(e) {
    e.preventDefault()
    try {
      const data = await api(isNew ? '/auth/register' : '/auth/login', Object.fromEntries(new FormData(e.target)))
      onToken(data.token)
    } catch (err) { setError(err.message) }
  }

  return (
    <form className="login" onSubmit={submit}>
      <h1>Expense Splitter</h1>
      {isNew && <input name="name" placeholder="Name" required />}
      <input name="email" type="email" placeholder="Email" required />
      <input name="password" type="password" placeholder="Password (8+ characters)" minLength={8} required />
      <button>{isNew ? 'Sign up' : 'Log in'}</button>
      <button type="button" onClick={() => setNew(!isNew)}>{isNew ? 'I have an account' : 'Create an account'}</button>
      <p className="error">{error}</p>
    </form>
  )
}
