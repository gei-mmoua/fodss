import React, { useEffect, useState, useCallback } from 'react'
import { WebGisMap } from '@gei/core-react-components'
import { WebGisConfig, IFeature, MapPosition } from '@webgis/webgis-core'
import { loadDashboardConfig } from '../pages/map/DashboardConfig'

export default function MapContainer({
  onFeatureClick,
}: {
  onFeatureClick?: (position: MapPosition, feature: IFeature | null) => void
}) {
  const [config, setConfig] = useState<WebGisConfig | null>(null)

  useEffect(() => {
    loadDashboardConfig().then(setConfig).catch(console.error)
  }, [])

  const handleFeatureClick = useCallback(
    (position: MapPosition, feature: IFeature | null) => {
      if (onFeatureClick) onFeatureClick(position, feature)
    },
    [onFeatureClick],
  )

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
