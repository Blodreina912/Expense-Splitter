import React, { useEffect, useState } from 'react'
import { api } from '../api/client.js'
import Group from '../components/Group.jsx'

export default function Dashboard({ onLogout }) {
  const [groups, setGroups] = useState([])
  const [selected, setSelected] = useState(null)
  const [error, setError] = useState('')
  const load = () => api('/groups').then(setGroups).catch(e => setError(e.message))
  useEffect(() => { load() }, [])

  async function create(e) {
    e.preventDefault()
    const form = e.target
    try { await api('/groups', { name: form.group.value }); form.reset(); load() }
    catch (err) { setError(err.message) }
  }

  return (
    <div className="layout">
      <aside>
        <h2>Groups</h2>
        {groups.map(g => <button key={g.id} onClick={() => setSelected(g)}>{g.name}</button>)}
        <form onSubmit={create}><input name="group" placeholder="New group" required /><button>+ Group</button></form>
        <button onClick={onLogout}>Log out</button>
        <p className="error">{error}</p>
      </aside>
      <main>{selected ? <Group key={selected.id} group={selected} /> : <p>Pick or create a group.</p>}</main>
    </div>
  )
}
