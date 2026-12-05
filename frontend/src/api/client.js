export async function api(path, body) {
  const token = localStorage.getItem('token')
  const res = await fetch('/api' + path, {
    method: body ? 'POST' : 'GET',
    headers: { 'Content-Type': 'application/json', ...(token && { Authorization: 'Bearer ' + token }) },
    body: body && JSON.stringify(body)
  })
  if (res.status === 401 && !path.startsWith('/auth')) { localStorage.removeItem('token'); location.reload() }
  const text = await res.text()
  const data = text ? JSON.parse(text) : null
  if (!res.ok) throw new Error(data?.message || data?.error || 'Request failed')
  return data
}

export const rupees = paise => (paise < 0 ? '-' : '') + '₹' + (Math.abs(paise) / 100).toFixed(2)
