import React, { useEffect, useState } from 'react'
import { getIncidents } from '../../api/incidents'

type IncidentView = {
  id: number
  title: string
  status?: string
}

export default function IncidentList() {
  const [incidents, setIncidents] = useState<IncidentView[]>([])

  useEffect(() => {
    let mounted = true
    getIncidents()
      .then((list) => {
        if (!mounted) return
        const mapped = (list || []).map((i: any) => ({ id: i.id, title: i.title || i.properties?.title || `Incident ${i.id}`, status: i.status || 'Unknown' }))
        if (mapped.length) setIncidents(mapped)
      })
      .catch(() => {
        // fallback sample data for local dev
        setIncidents([
          { id: 1, title: 'Levee breach reported', status: 'Open' },
          { id: 2, title: 'Road flooding', status: 'Investigating' },
        ])
      })

    return () => { mounted = false }
  }, [])

  return (
    <div className="bg-white shadow p-4">
      <h2 className="text-lg font-semibold mb-2">Incidents</h2>
      <ul>
        {incidents.map((i) => (
          <li key={i.id} className="py-2 border-b last:border-b-0">
            <div className="flex justify-between">
              <div>{i.title}</div>
              <div className="text-sm text-gray-600">{i.status}</div>
            </div>
          </li>
        ))}
      </ul>
    </div>
  )
}
