import React, { useState } from 'react'
import MapContainer from '../components/MapContainer'
import { IFeature } from '@webgis/webgis-core'
import IncidentDetailModal from '../components/IncidentDetailModal'

export default function MapViewer() {
  const [selectedFeature, setSelectedFeature] = useState<IFeature | null>(null)
  function isIncidentFeature(feature: IFeature | null) {
    if (!feature) return false
    const p: any = feature.properties || {}
    return Boolean(p?.incidentId || p?.incident_id || p?.id || feature.layerId?.toLowerCase().includes('incident') || p?.type === 'incident')
  }

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <div className="lg:col-span-2 h-[70vh] bg-white shadow">
        <MapContainer onFeatureClick={(pos, feature) => {
          if (isIncidentFeature(feature)) setSelectedFeature(feature)
        }} />
      </div>
      <aside className="lg:col-span-1">
        <div className="bg-white p-4 shadow mb-4">Map controls and legend (placeholder)</div>
        <div className="bg-white p-4 shadow">Layers and overlays (placeholder)</div>
      </aside>

      {selectedFeature && (
        <IncidentDetailModal feature={selectedFeature} onClose={() => setSelectedFeature(null)} />
      )}
    </div>
  )
}
