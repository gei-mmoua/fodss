import React, { useEffect, useState, useCallback } from 'react'
import { WebGisMap } from '@gei/core-react-components'
import { WebGisConfig, IFeature, MapPosition } from '@webgis/webgis-core'
import { loadDashboardConfig } from '../pages/map/DashboardConfig'

export default function MapContainer() {
  const [config, setConfig] = useState<WebGisConfig | null>(null)
  const [selectedFeature, setSelectedFeature] = useState<IFeature | null>(null)

  useEffect(() => {
    loadDashboardConfig().then(setConfig).catch(console.error)
  }, [])

  const handleFeatureClick = useCallback((position: MapPosition, feature: IFeature | null) => {
    if (feature?.properties && Object.keys(feature.properties).length > 0) {
      setSelectedFeature(feature)
    }
  }, [])

  if (!config) return <div className="flex items-center justify-center">Loading map…</div>

  return (
    <WebGisMap
      className="h-auto grow relative"
      config={config}
      provider="Esri"
      onFeatureClick={handleFeatureClick}
    />
  )
}
