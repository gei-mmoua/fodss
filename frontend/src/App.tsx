import React from 'react'
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom'
import Home from './pages/Home'
import MapViewer from './pages/MapViewer'
import IncidentList from './pages/incidents/IncidentList'

export default function App() {
  return (
    <BrowserRouter>
      <div className="min-h-screen">
        <header className="bg-white shadow p-4">
          <nav className="container mx-auto flex gap-4">
            <Link to="/" className="font-semibold">Home</Link>
            <Link to="/map">Map</Link>
            <Link to="/incidents">Incidents</Link>
          </nav>
        </header>

        <main className="container mx-auto p-4">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/map" element={<MapViewer />} />
            <Route path="/incidents" element={<IncidentList />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  )
}
