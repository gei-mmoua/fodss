import React from 'react'

export default function Home() {
  return (
    <div className="prose">
      <h2>FODSS — Flood Operations Data Sharing System</h2>
      <p>Welcome to the FODSS prototype. Use the navigation to open the map or incidents list.</p>
      <ul>
        <li>Map Viewer: interactive map with layers and popups.</li>
        <li>Incidents: list and detail view including attachments.</li>
      </ul>
    </div>
  )
}
