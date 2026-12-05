import React, { useEffect, useState } from 'react'
import { api, rupees } from '../api/client.js'
import ExpenseForm from './ExpenseForm.jsx'

export default function Group({ group }) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const base = `/groups/${group.id}`

  async function load() {
    const [members, balances, payments, expenses] = await Promise.all(
      ['/members', '/balances', '/settlements/suggested', '/expenses'].map(p => api(base + p)))
    setData({ members, balances, payments, expenses })
  }
  async function run(action) {
    try { setError(''); await action(); await load(); return true } catch (e) { setError(e.message); return false }
  }
  useEffect(() => { run(async () => {}) }, [])

  if (!data) return <p>{error || 'Loading...'}</p>
  const name = id => data.members.find(m => m.id === id)?.name

  return (
    <>
      <h2>{group.name}</h2>
      <p className="error">{error}</p>
      <form onSubmit={e => { e.preventDefault(); const f = e.target; run(async () => { await api(base + '/members', { email: f.email.value }); f.reset() }) }}>
        <input name="email" type="email" placeholder="Add member by email" required /><button>Add</button>
      </form>
      <h3>Balances</h3>
      <ul>{data.members.map(m => <li key={m.id}>{m.name}: <span className={data.balances[m.id] < 0 ? 'owes' : 'gets'}>{rupees(data.balances[m.id])}</span></li>)}</ul>
      <h3>Settle up</h3>
      <ul>{data.payments.map(p => (
        <li key={`${p.from}-${p.to}`}>{name(p.from)} pays {name(p.to)} {rupees(p.amountPaise)}{' '}
          <button onClick={() => run(() => api(base + '/settlements', p))}>Mark paid</button></li>
      ))}</ul>
      <ExpenseForm members={data.members} onAdd={body => run(() => api(base + '/expenses', body))} />
      <h3>Expenses</h3>
      <ul>{data.expenses.map(x => <li key={x.id}>{x.description}: {rupees(x.amountPaise)} paid by {x.paidBy}</li>)}</ul>
    </>
  )
}
