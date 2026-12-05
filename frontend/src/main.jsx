import React, { useState } from 'react'
import { createRoot } from 'react-dom/client'
import Login from './pages/Login.jsx'
import Dashboard from './pages/Dashboard.jsx'
import './styles.css'

function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const save = t => { t ? localStorage.setItem('token', t) : localStorage.removeItem('token'); setToken(t) }
  return token ? <Dashboard onLogout={() => save(null)} /> : <Login onToken={save} />
}

createRoot(document.getElementById('root')).render(<App />)
