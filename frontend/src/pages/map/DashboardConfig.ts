import { WebGisConfig } from '@webgis/webgis-core'

const defaultConfig = {
  title: 'FODSS Map',
  provider: 'Esri',
  view: {
    center: [-121.4944, 38.5816],
    zoom: 10,
  },
  layers: [],
} as unknown as WebGisConfig

export async function loadDashboardConfig(): Promise<WebGisConfig> {
  // Attempt to fetch from configured backend URL first (Vite env or proxy)
  const configuredUrl = (import.meta.env as any).VITE_MAP_CONFIG_URL || '/service/map/config'

  try {
    const res = await fetch(configuredUrl)
    if (res.ok) {
      const json = await res.json()
      return json as WebGisConfig
    }
  } catch (err) {
    console.warn('loadDashboardConfig: failed to fetch configured url', configuredUrl, err)
  }

  // Fallback to a local sample config (served from public/)
  try {
    const res2 = await fetch('/map-config.sample.json')
    if (res2.ok) return (await res2.json()) as WebGisConfig
  } catch (err) {
    console.warn('loadDashboardConfig: failed to load local sample config', err)
  }

  // Final fallback to built-in default
  return defaultConfig
}
