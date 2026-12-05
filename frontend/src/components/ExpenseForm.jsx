import React, { useState } from 'react'

export default function ExpenseForm({ members, onAdd }) {
  const [type, setType] = useState('EQUAL')

  async function submit(e) {
    e.preventDefault()
    const form = e.target
    const f = new FormData(form)
    // rupees -> paise, and percent -> basis points: both are x100
    const hundred = v => Math.round(Number(v) * 100)
    const ok = await onAdd({
      description: f.get('description'),
      amountPaise: hundred(f.get('amount')),
      paidBy: Number(f.get('paidBy')),
      type,
      values: type === 'EQUAL' ? null : Object.fromEntries(members.map(m => [m.id, hundred(f.get('share' + m.id))]))
    })
    if (ok) { form.reset(); setType('EQUAL') }
  }

  return (
    <form onSubmit={submit}>
      <h3>Add expense</h3>
      <input name="description" placeholder="Description" required />
      <input name="amount" type="number" step="0.01" min="0.01" placeholder="Amount (₹)" required />
      <select name="paidBy">{members.map(m => <option key={m.id} value={m.id}>Paid by {m.name}</option>)}</select>
      <select value={type} onChange={e => setType(e.target.value)}>
        <option value="EQUAL">Split equally</option><option value="EXACT">Exact amounts</option><option value="PERCENT">Percentages</option>
      </select>
      {type !== 'EQUAL' && members.map(m => (
        <label key={m.id}>{m.name} ({type === 'EXACT' ? '₹' : '%'})
          <input name={'share' + m.id} type="number" step="0.01" min="0" required />
        </label>
      ))}
      <button>Add</button>
    </form>
  )
}
