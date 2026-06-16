import React, { useEffect, useState } from 'react'
import { IFeature } from '@webgis/webgis-core'
import { getIncident, uploadAttachment, downloadAttachment, deleteAttachment, Incident as ApiIncident, Attachment } from '../api/incidents'

export default function IncidentDetailModal({ feature, onClose }:
  { feature: IFeature; onClose: () => void }) {
  const [incident, setIncident] = useState<ApiIncident | null>(null)
  const [attachments, setAttachments] = useState<Attachment[]>([])
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [loading, setLoading] = useState(false)
  const [uploading, setUploading] = useState(false)

  function detectIncidentId(f: IFeature): number | undefined {
    const p: any = f?.properties || {}
    return p?.incidentId ?? p?.incident_id ?? p?.id ?? (p?.incident && p.incident.id ? p.incident.id : undefined)
  }

  const incidentId = detectIncidentId(feature)

  useEffect(() => {
    if (!incidentId) return
    setLoading(true)
    getIncident(incidentId)
      .then((inc) => {
        setIncident(inc)
        setAttachments(inc.attachments || [])
      })
      .catch((err) => console.warn('Failed to load incident', err))
      .finally(() => setLoading(false))
  }, [feature, incidentId])

  async function handleUpload() {
    if (!selectedFile || !incidentId) return
    setUploading(true)
    try {
      await uploadAttachment(incidentId, selectedFile)
      const inc = await getIncident(incidentId)
      setIncident(inc)
      setAttachments(inc.attachments || [])
      setSelectedFile(null)
    } catch (err) {
      console.error(err)
      alert('Upload failed')
    } finally {
      setUploading(false)
    }
  }

  async function handleDownload(a: Attachment) {
    if (!incidentId) return
    try {
      const { blob, fileName, contentType } = await downloadAttachment(incidentId, a.id)
      const url = URL.createObjectURL(blob)
      const aEl = document.createElement('a')
      aEl.href = url
      aEl.download = fileName || a.file_name || 'attachment'
      document.body.appendChild(aEl)
      aEl.click()
      aEl.remove()
      URL.revokeObjectURL(url)
    } catch (err) {
      console.error(err)
      alert('Download failed')
    }
  }

  async function handleDelete(a: Attachment) {
    if (!incidentId) return
    if (!confirm('Delete attachment?')) return
    try {
      await deleteAttachment(incidentId, a.id)
      const inc = await getIncident(incidentId)
      setIncident(inc)
      setAttachments(inc.attachments || [])
    } catch (err) {
      console.error(err)
      alert('Delete failed')
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="absolute inset-0 bg-black/50" onClick={onClose} />
      <div className="bg-white shadow rounded p-6 z-10 w-full max-w-2xl">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-xl font-semibold">{incident ? (incident.title || 'Incident Detail') : 'Feature Detail'}</h3>
          <button className="text-gray-600" onClick={onClose}>Close</button>
        </div>

        <div className="prose">
          <h4>Layer: {feature.layerId}</h4>
          <pre className="bg-gray-100 p-2 overflow-auto text-sm">{JSON.stringify(feature.properties, null, 2)}</pre>
        </div>

        <div className="mt-4">
          <h5 className="font-semibold">Attachments</h5>
          {loading ? (
            <div>Loading attachments…</div>
          ) : (
            <div>
              {attachments.length === 0 && <p className="text-sm text-gray-600">No attachments</p>}
              <ul>
                {attachments.map((a) => (
                  <li key={a.id} className="flex items-center justify-between py-2 border-b last:border-b-0">
                    <div className="truncate">{a.file_name} <span className="text-xs text-gray-500">({Math.round((a.size||0)/1024)} KB)</span></div>
                    <div className="flex gap-2">
                      <button className="text-sm text-blue-600" onClick={() => handleDownload(a)}>Download</button>
                      <button className="text-sm text-red-600" onClick={() => handleDelete(a)}>Delete</button>
                    </div>
                  </li>
                ))}
              </ul>

              <div className="mt-3 flex items-center">
                <input type="file" onChange={(e) => setSelectedFile(e.target.files ? e.target.files[0] : null)} />
                <button className="ml-2 bg-blue-600 text-white px-3 py-1 rounded" onClick={handleUpload} disabled={!selectedFile || uploading}>
                  {uploading ? 'Uploading…' : 'Upload'}
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
