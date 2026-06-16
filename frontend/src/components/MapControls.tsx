import React from 'react'

export default function MapControls() {
  const setBasemap = (bm: string) => {
    localStorage.setItem('fodss_basemap', bm)
    window.dispatchEvent(new CustomEvent('basemapChange', { detail: bm }))
  }

  return (
    <div style={{ marginBottom: 8 }}>
      <label>Basemap: </label>
      <select onChange={e => setBasemap(e.target.value)} defaultValue={localStorage.getItem('fodss_basemap') || 'arcgis-topographic'}>
        <option value="arcgis-topographic">Topographic</option>
        <option value="streets">Streets</option>
        <option value="satellite">Satellite</option>
      </select>
    </div>
  )
}
